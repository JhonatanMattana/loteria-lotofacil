package br.com.loteria.api;

import java.net.SocketTimeoutException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.enums.ModalidadeEnum;
import br.com.loteria.exception.LoteriaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class LoteriaClient {

    private static final String URL_BASE = "https://servicebus2.caixa.gov.br/portaldeloterias/api";
    private final RestTemplate restTemplate;

    public LoteriaClient(@Value("${loteria.caixa.connect-timeout-ms:2000}") int conexaoMs,
                         @Value("${loteria.caixa.read-timeout-ms:8000}") int leituraMs) {
        if (conexaoMs <= 0 || leituraMs <= 0) {
            throw new IllegalArgumentException("Os tempos de espera da Caixa devem ser positivos.");
        }
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(conexaoMs);
        factory.setReadTimeout(leituraMs);
        this.restTemplate = new RestTemplate(factory);
    }

    public BaixarResultadoDTO buscarResultado(Integer numeroConcurso, String modalidade) {
        return consultar(numeroConcurso, modalidade).orElseThrow(() ->
                new LoteriaException("Resultado indisponível na Caixa.", HttpErrorStatusEnum.NOT_FOUND));
    }

    public boolean verificarSorteioSite(Integer numeroConcurso, String modalidade) {
        return consultar(numeroConcurso, modalidade).isPresent();
    }

    private Optional<BaixarResultadoDTO> consultar(Integer numero, String modalidade) {
        if (!ModalidadeEnum.LOTOFACIL.getDescricao().equalsIgnoreCase(modalidade)) {
            throw new LoteriaException("Modalidade inválida.", HttpErrorStatusEnum.BAD_REQUEST);
        }
        try {
            var resposta = restTemplate.getForEntity(URL_BASE + "/lotofacil/{numero}", BaixarResultadoDTO.class, numero);
            if (resposta.getStatusCode() == HttpStatus.NO_CONTENT) {
                return Optional.empty();
            }
            var dto = resposta.getBody();
            if (!resposta.getStatusCode().is2xxSuccessful() || dto == null || dto.getNumero() == null
                    || dto.getNumero().intValue() != numero || dto.getDataApuracao() == null
                    || !dezenasValidas(dto.getDezenasSorteadasOrdemSorteio())
                    || !listasConferem(dto)) {
                throw new LoteriaException("Resultado incompleto ou divergente para o concurso " + numero + ".",
                        HttpErrorStatusEnum.BAD_GATEWAY);
            }
            dto.setModalidade(ModalidadeEnum.LOTOFACIL);
            return Optional.of(dto);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (ResourceAccessException e) {
            if (e.getMostSpecificCause() instanceof SocketTimeoutException) {
                throw new LoteriaException("Tempo de espera da Caixa excedido.", HttpErrorStatusEnum.GATEWAY_TIMEOUT);
            }
            throw new LoteriaException("Falha de conexão com a Caixa.", HttpErrorStatusEnum.BAD_GATEWAY);
        } catch (RestClientException e) {
            throw new LoteriaException("Falha ao consultar a Caixa.", HttpErrorStatusEnum.BAD_GATEWAY);
        }
    }

    private static boolean dezenasValidas(List<Byte> dezenas) {
        return dezenas != null && dezenas.size() == 15
                && dezenas.stream().allMatch(d -> d != null && d >= 1 && d <= 25)
                && new HashSet<>(dezenas).size() == 15;
    }

    private static boolean listasConferem(BaixarResultadoDTO dto) {
        var lista = dto.getListaDezenas();
        return lista == null || (dezenasValidas(lista)
                && new HashSet<>(lista).containsAll(dto.getDezenasSorteadasOrdemSorteio()));
    }
}
