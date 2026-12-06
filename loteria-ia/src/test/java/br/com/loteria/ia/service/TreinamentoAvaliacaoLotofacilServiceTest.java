package br.com.loteria.ia.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO.AvaliacaoModeloDTO;

public class TreinamentoAvaliacaoLotofacilServiceTest {

	@Test
	public void comparaModelosComDivisaoCronologicaEBaselineDePresenca() {
		ClassificacaoLotofacilService classificacaoService = new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> criarResultados(inicio, fim));
		TreinamentoAvaliacaoLotofacilService service =
				new TreinamentoAvaliacaoLotofacilService(classificacaoService);

		TreinamentoAvaliacaoLotofacilDTO resultado = service.avaliar(1, 120);

		assertEquals(120, resultado.getTotalConcursos());
		assertEquals(49, resultado.getConcursosTreino());
		assertEquals(21, resultado.getConcursosTeste());
		assertMetricasValidas(resultado.getRegressaoLogistica());
		assertMetricasValidas(resultado.getRandomForest());
		assertEquals(60.0, resultado.getBaselinePresenca().getAcuraciaPercentual(), 0.0001);
		assertEquals(60.0, resultado.getBaselinePresenca().getPrecisaoPercentual(), 0.0001);
		assertEquals(100.0, resultado.getBaselinePresenca().getRecallPercentual(), 0.0001);
		assertEquals(75.0, resultado.getBaselinePresenca().getF1Percentual(), 0.0001);
	}

	private void assertMetricasValidas(AvaliacaoModeloDTO metricas) {
		assertTrue(Double.isFinite(metricas.getAcuraciaPercentual()));
		assertTrue(Double.isFinite(metricas.getPrecisaoPercentual()));
		assertTrue(Double.isFinite(metricas.getRecallPercentual()));
		assertTrue(Double.isFinite(metricas.getF1Percentual()));
		assertTrue(metricas.getAcuraciaPercentual() >= 0 && metricas.getAcuraciaPercentual() <= 100);
		assertTrue(metricas.getPrecisaoPercentual() >= 0 && metricas.getPrecisaoPercentual() <= 100);
		assertTrue(metricas.getRecallPercentual() >= 0 && metricas.getRecallPercentual() <= 100);
		assertTrue(metricas.getF1Percentual() >= 0 && metricas.getF1Percentual() <= 100);
	}

	private static List<DezenaSorteioLotofacilDTO> criarResultados(Short inicio, Short fim) {
		List<DezenaSorteioLotofacilDTO> resultados = new ArrayList<>();
		for (int concurso = inicio; concurso <= fim; concurso++) {
			int primeiraDezena = (concurso * 7) % 25;
			for (int indice = 0; indice < 15; indice++) {
				DezenaSorteioLotofacilDTO resultado = new DezenaSorteioLotofacilDTO();
				resultado.setNumeroConcurso((short) concurso);
				resultado.setDezena((byte) ((primeiraDezena + indice) % 25 + 1));
				resultados.add(resultado);
			}
		}
		return resultados;
	}
}
