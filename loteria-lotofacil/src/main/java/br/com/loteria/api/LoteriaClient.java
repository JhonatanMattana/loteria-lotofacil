package br.com.loteria.api;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.enums.ModalidadeEnum;
import br.com.loteria.exception.LoteriaException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LoteriaClient {

    // Exemplo de URL válida: portaldeloterias/api/lotofacil/3370
    private static final String URL_BASE = "https://servicebus2.caixa.gov.br/portaldeloterias/api";

    private final RestTemplate restTemplate;

    public LoteriaClient() {
        this.restTemplate = new RestTemplate();
    }

    public BaixarResultadoDTO buscarResultado(Integer numeroConcurso, String modalidade) {
		ResponseEntity<BaixarResultadoDTO> response = request(numeroConcurso, modalidade);
		BaixarResultadoDTO resultado = response.getBody();
		if (!response.getStatusCode().is2xxSuccessful() || resultado == null) {
			throw new LoteriaException("Erro ao chamar API da Caixa", HttpErrorStatusEnum.INTERNAL_ERROR);
		}
		resultado.setModalidade(ModalidadeEnum.valueOf(modalidade.toUpperCase()));
		return resultado;
    }

    public Boolean verificarSorteioSite(Integer numeroConcurso, String modalidade) {
		ResponseEntity<BaixarResultadoDTO> response = request(numeroConcurso, modalidade);
		return response.getStatusCode().is2xxSuccessful() && response.hasBody();
    }

    private ResponseEntity<BaixarResultadoDTO> request(Integer numeroConcurso, String modalidade) {
        final String URL = getRrl(modalidade);
		return restTemplate.getForEntity(URL + "/" + numeroConcurso, BaixarResultadoDTO.class);
    }

    private String getRrl(String modalidade) {
        return URL_BASE + "/" + getModalidadeLowerCase(modalidade);
    }


    private String getModalidadeLowerCase(String modalidade) {
        return ModalidadeEnum.getDescricaoLowerCase(modalidade);
    }

}