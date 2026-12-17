package br.com.loteria.ia.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO;

public class AgrupamentoPadroesLotofacilServiceTest {

	@Test
	public void agrupaConcursosPelosPadroesEstruturaisComSmile() {
		AgrupamentoPadroesLotofacilService service = new AgrupamentoPadroesLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> criarResultados(inicio, fim, -1));

		AgrupamentoPadroesLotofacilDTO resultado = service.agrupar(1, 60, 2);

		assertEquals(60, resultado.getTotalConcursos());
		assertTrue(resultado.getQualidade().silhueta() >= -1 && resultado.getQualidade().silhueta() <= 1);
		assertTrue(resultado.getQualidade().estabilidade() >= 0 && resultado.getQualidade().estabilidade() <= 1);
		assertEquals(2, resultado.getClusters().size());
		assertEquals(60, resultado.getClusters().stream()
				.mapToInt(AgrupamentoPadroesLotofacilDTO.ClusterDTO::getTotalConcursos).sum());
		assertTrue(resultado.getClusters().stream().allMatch(cluster ->
				cluster.getTotalConcursos() > 0
						&& Double.isFinite(cluster.getPercentualConcursos())
						&& cluster.getDistribuicaoFaixas().size() == 5
						&& cluster.getDezenasFrequentes().size() == 25
						&& !cluster.getConcursosRepresentativos().isEmpty()));
		assertEquals(100.0, resultado.getClusters().stream()
				.mapToDouble(AgrupamentoPadroesLotofacilDTO.ClusterDTO::getPercentualConcursos).sum(), 0.0001);
		List<Double> somasMedias = resultado.getClusters().stream()
				.map(AgrupamentoPadroesLotofacilDTO.ClusterDTO::getSomaMedia)
				.sorted()
				.toList();
		assertEquals(120.0, somasMedias.get(0), 0.0001);
		assertEquals(270.0, somasMedias.get(1), 0.0001);
	}

	@Test
	public void informaConcursosAusentesSemInterromperOAgrupamento() {
		AgrupamentoPadroesLotofacilService service = new AgrupamentoPadroesLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> criarResultados(inicio, fim, 30));

		AgrupamentoPadroesLotofacilDTO resultado = service.agrupar(1, 60, 2);

		assertEquals(59, resultado.getTotalConcursos());
		assertEquals(1, resultado.getConcursosAusentes());
		assertEquals(List.of(30), resultado.getExemplosConcursosAusentes());
	}

	@Test(expected = LoteriaException.class)
	public void rejeitaQuantidadeDeGruposForaDoIntervaloPermitido() {
		AgrupamentoPadroesLotofacilService service = new AgrupamentoPadroesLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> List.of());

		service.agrupar(1, 60, 1);
	}

	private static List<DezenaSorteioLotofacilDTO> criarResultados(
			Short inicio, Short fim, int concursoAusente) {
		List<DezenaSorteioLotofacilDTO> resultados = new ArrayList<>();
		for (int concurso = inicio; concurso <= fim; concurso++) {
			if (concurso == concursoAusente) {
				continue;
			}
			int primeiraDezena = concurso % 2 == 0 ? 11 : 1;
			for (int indice = 0; indice < 15; indice++) {
				DezenaSorteioLotofacilDTO resultado = new DezenaSorteioLotofacilDTO();
				resultado.setNumeroConcurso((short) concurso);
				resultado.setDezena((byte) (primeiraDezena + indice));
				resultados.add(resultado);
			}
		}
		return resultados;
	}
}
