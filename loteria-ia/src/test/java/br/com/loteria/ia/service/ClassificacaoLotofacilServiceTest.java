package br.com.loteria.ia.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.ClassificacaoLotofacilDTO;

public class ClassificacaoLotofacilServiceTest {

	@Test
	public void avaliaCronologicamenteEClassificaAsVinteECincoDezenasComSmile() {
		ClassificacaoLotofacilService service = new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> criarResultados(inicio, fim));

		ClassificacaoLotofacilDTO resultado = service.classificar(1, 120);

		assertEquals(120, resultado.getTotalConcursos());
		assertEquals(49, resultado.getConcursosTreino());
		assertEquals(21, resultado.getConcursosTeste());
		assertEquals(121, resultado.getProximoConcurso());
		assertEquals(60.0, resultado.getAcuraciaBaselinePercentual(), 0.0001);
		assertTrue(Double.isFinite(resultado.getAcuraciaModeloPercentual()));
		assertEquals(25, resultado.getClassificacoes().size());
		assertTrue(resultado.getClassificacoes().stream().allMatch(item ->
				item.getProbabilidadePresencaPercentual() >= 0
						&& item.getProbabilidadePresencaPercentual() <= 100
						&& item.getClassificacao() != null));
	}

	@Test
	public void janelasMoveisEquivalemAContagemDiretaInclusiveNoCorteENoProximoConcurso() {
		var service = new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) -> criarResultados(inicio, fim));
		var dados = service.prepararDados(101, 230);
		boolean[][] p = dados.presencas();
		int linha = 0;
		for (int alvo = 50; alvo <= p.length; alvo++) {
			for (int d = 0; d < 25; d++) {
				double[] esperado = new double[5];
				int coluna = 0;
				for (int janela : new int[]{10, 30, 50}) {
					int total = 0;
					for (int i = alvo - janela; i < alvo; i++) {
						if (p[i][d]) total++;
					}
					esperado[coluna++] = (double) total / janela;
				}
				int atraso = 1;
				while (atraso < 50 && !p[alvo - atraso][d]) atraso++;
				esperado[3] = atraso / 50.0;
				esperado[4] = (d + 1) / 25.0;
				if (alvo == p.length) {
					assertArrayEquals(esperado, dados.atributosProximo()[d], 0);
					continue;
				}
				boolean treino = alvo < dados.primeiroConcursoTeste();
				int indice = treino ? linha : linha - dados.atributosTreino().length;
				assertArrayEquals(esperado, dados.todosAtributos()[linha], 0);
				assertArrayEquals(esperado, (treino ? dados.atributosTreino() : dados.atributosTeste())[indice], 0);
				assertEquals(p[alvo][d] ? 1 : 0, dados.todosResultados()[linha++]);
				assertEquals(p[alvo][d] ? 1 : 0, (treino ? dados.resultadosTreino() : dados.resultadosTeste())[indice]);
			}
		}
	}

	@Test(expected = LoteriaException.class)
	public void rejeitaPeriodosComConcursosAusentes() {
		ClassificacaoLotofacilService service = new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordenacao) ->
						criarResultadosComFalha(inicio, fim, 60));

		service.classificar(1, 120);
	}

	private static List<DezenaSorteioLotofacilDTO> criarResultados(Short inicio, Short fim) {
		return criarResultadosComFalha(inicio, fim, -1);
	}

	private static List<DezenaSorteioLotofacilDTO> criarResultadosComFalha(
			Short inicio, Short fim, int concursoAusente) {
		List<DezenaSorteioLotofacilDTO> resultados = new ArrayList<>();
		for (int concurso = inicio; concurso <= fim; concurso++) {
			if (concurso == concursoAusente) {
				continue;
			}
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
