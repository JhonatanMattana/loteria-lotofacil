package br.com.loteria;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.util.stream.Stream;

import br.com.loteria.api.LoteriaClient;
import br.com.loteria.entidade.ConcursoLotofacil;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.repository.local.BaixarResultadoRepositoryLocal;
import br.com.loteria.service.BaixarResultadoService;
import br.com.loteria.service.local.ConcursoServiceLocal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestTemplate;

class ImportacaoLotofacilTest {
    private static final String ORDEM = "[25,2,3,4,5,6,7,8,9,10,11,12,13,14,15]";
    private static final String VALIDO = """
            {"numero":42,"dataApuracao":"12/09/2026",
             "listaDezenas":["02","03","04","05","06","07","08","09","10","11","12","13","14","15","25"],
             "dezenasSorteadasOrdemSorteio":%s}
            """.formatted(ORDEM);

    private final LoteriaClient cliente = new LoteriaClient(2000, 8000);
    private final MockRestServiceServer caixa = MockRestServiceServer.bindTo(
            (RestTemplate) ReflectionTestUtils.getField(cliente, "restTemplate")).build();
    private final BaixarResultadoRepositoryLocal repo = mock(BaixarResultadoRepositoryLocal.class);
    private final BaixarResultadoService servico = new BaixarResultadoService(repo, cliente, mock(ConcursoServiceLocal.class));

    private void responder(ResponseCreator resposta) {
        caixa.expect(requestTo("https://servicebus2.caixa.gov.br/portaldeloterias/api/lotofacil/42"))
                .andRespond(resposta);
    }

    @AfterEach
    void verificarChamadas() {
        caixa.verify();
    }

    @Test
    void reutilizaPreviaUmaVezSemNovaConsultaExterna() {
        responder(withSuccess(VALIDO, MediaType.APPLICATION_JSON));
        var previa = servico.porNumeroConcurso(42, "lotofacil").getPreviaId();
        assertThrows(LoteriaException.class, () -> servico.salvarResultado((short) 43, "lotofacil", previa));
        servico.salvarResultado((short) 42, "lotofacil", previa);
        assertThrows(LoteriaException.class, () -> servico.salvarResultado((short) 42, "lotofacil", previa));
        verify(repo).salvarConcurso(any());
    }

    @Test
    void preservaOrdemEDataDaCaixa() {
        responder(withSuccess(VALIDO, MediaType.APPLICATION_JSON));
        servico.salvarResultado((short) 42, "LOTOFACIL");
        var captor = ArgumentCaptor.forClass(ConcursoLotofacil.class);
        verify(repo).salvarConcurso(captor.capture());
        var sorteio = captor.getValue().getSorteioLotofacil();
        assertEquals(LocalDate.of(2026, 9, 12), sorteio.getDataApuracao());
        assertEquals(15, sorteio.getDezenasLotofacil().size());
        assertEquals(25, sorteio.getDezenasLotofacil().get(0).getDezena().intValue());
        assertEquals(15, sorteio.getDezenasLotofacil().get(14).getOrdem().intValue());
    }

    static Stream<String> invalidos() {
        return Stream.of("", VALIDO.replace("42", "43"), VALIDO.replace("12/09", "31/02"),
                VALIDO.replace("\"12/09/2026\"", "null"), VALIDO.replace(ORDEM, "null"),
                VALIDO.replace(ORDEM, "[]"), VALIDO.replace("[25,", "["), VALIDO.replace("[25,", "[1,25,"),
                VALIDO.replace("[25,", "[2,"), VALIDO.replace("[25,", "[26,"), VALIDO.replace("[25,", "[0,"),
                VALIDO.replace("[25,", "[null,"), VALIDO.replace("[25,", "[1,"));
    }

    @ParameterizedTest
    @MethodSource("invalidos")
    void rejeitaRespostaInvalidaSemPersistir(String corpo) {
        responder(withSuccess(corpo, MediaType.APPLICATION_JSON));
        var erro = assertThrows(LoteriaException.class, () -> servico.salvarResultado((short) 42, "lotofacil"));
        assertEquals(502, erro.getErrorCode());
        verifyNoInteractions(repo);
    }

    @Test
    void distingueDisponibilidadeDeAusencia() {
        responder(withSuccess(VALIDO, MediaType.APPLICATION_JSON));
        responder(withNoContent());
        responder(withStatus(HttpStatus.NOT_FOUND));
        assertTrue(servico.verificarSorteioSite(42, "lotofacil").disponivel());
        assertFalse(servico.verificarSorteioSite(42, "lotofacil").disponivel());
        assertFalse(servico.verificarSorteioSite(42, "lotofacil").disponivel());
    }

    @Test
    void propagaFalhaTecnicaETempoExcedido() {
        responder(withServerError());
        responder(withException(new SocketTimeoutException()));
        for (int codigo : new int[]{502, 504}) {
            var erro = assertThrows(LoteriaException.class, () -> servico.verificarSorteioSite(42, "lotofacil"));
            assertEquals(codigo, erro.getErrorCode());
        }
    }
}
