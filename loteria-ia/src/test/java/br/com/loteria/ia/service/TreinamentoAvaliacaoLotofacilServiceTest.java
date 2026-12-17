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

	@Test
	public void dezPedidosCompartilhamUmCalculoEPrevisoesSaoReproduziveis() throws Exception {
		var dados = new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordem) -> criarResultados(inicio, fim));
		var chamadas = new java.util.concurrent.atomic.AtomicInteger();
		var servico = new TreinamentoAvaliacaoLotofacilService(dados) {
			@Override
			TreinamentoAvaliacaoLotofacilDTO calcular(ClassificacaoLotofacilService.DadosTreinamento base, String hash) {
				chamadas.incrementAndGet();
				return super.calcular(base, hash);
			}
		};
		var pool = java.util.concurrent.Executors.newFixedThreadPool(10);
		try {
			var barreira = new java.util.concurrent.CyclicBarrier(10);
			long inicio = System.nanoTime();
			var pedidos = pool.invokeAll(java.util.Collections.nCopies(10,
					(java.util.concurrent.Callable<TreinamentoAvaliacaoLotofacilDTO>) () -> {
						barreira.await();
						return servico.avaliar(1, 120);
					}));
			var primeira = pedidos.get(0).get();
			for (var pedido : pedidos) org.junit.Assert.assertSame(primeira, pedido.get());
			assertEquals(1, chamadas.get());
			System.out.println("CARGA 10 pedidos / 120 concursos / 1 cálculo, ms=" + (System.nanoTime()-inicio)/1000000);
			var outra = new TreinamentoAvaliacaoLotofacilService(dados).avaliar(1, 120);
			assertEquals(84, primeira.getPrevisoes().size());
			assertEquals(5, primeira.getValidacao().sensibilidade().size());
			assertEquals(0.24, primeira.getValidacao().reserva().get(3).brier(), 1e-9);
			for (int i = 0; i < 84; i++) {
				var p = primeira.getPrevisoes().get(i);
				var q = outra.getPrevisoes().get(i);
				assertTrue(p.treinoAte() < p.concurso());
				assertEquals(15, java.util.Arrays.stream(p.jogo()).distinct().count());
				org.junit.Assert.assertArrayEquals(p.jogo(), q.jogo());
				org.junit.Assert.assertArrayEquals(p.probabilidades(), q.probabilidades(), 1e-12);
			}
		} finally {
			pool.shutdownNow();
		}
	}

	@Test
	public void correcaoDoUltimoSorteioInvalidaCacheSemMudarPrevisoesAnteriores() {
		var dados = criarResultados((short) 1, (short) 120);
		var servico = new TreinamentoAvaliacaoLotofacilService(new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordem) -> dados));
		var antes = servico.avaliar(1, 120);
		dados.removeIf(d -> d.getNumeroConcurso() == 120);
		for (byte dezena = 1; dezena <= 15; dezena++) dados.add(new DezenaSorteioLotofacilDTO((short) 120, dezena));
		var depois = servico.avaliar(1, 120);
		assertTrue(!antes.getValidacao().hashDados().equals(depois.getValidacao().hashDados()));
		for (int i = 0; i < antes.getPrevisoes().size(); i++) {
			var a = antes.getPrevisoes().get(i);
			var b = depois.getPrevisoes().get(i);
			org.junit.Assert.assertArrayEquals(a.probabilidades(), b.probabilidades(), 1e-12);
			org.junit.Assert.assertArrayEquals(a.jogo(), b.jogo());
		}
	}

	@Test
	public void publicaComparacaoSinteticaReproduzivel() {
		var rng = new java.util.Random(987);
		var lista = new java.util.ArrayList<>(java.util.stream.IntStream.rangeClosed(1, 25).boxed().toList());
		var dados = new ArrayList<DezenaSorteioLotofacilDTO>();
		for (int n = 1; n <= 300; n++) {
			java.util.Collections.shuffle(lista, rng);
			for (int d : lista.subList(0, 15)) dados.add(new DezenaSorteioLotofacilDTO((short)n, (byte)d));
		}
		var servico = new TreinamentoAvaliacaoLotofacilService(new ClassificacaoLotofacilService(
				(numero, inicio, fim, ganhador, filtro, ordem) -> dados));
		var avaliacao = servico.avaliar(1, 300);
		for (var m : avaliacao.getValidacao().reserva()) {
			assertEquals(25, java.util.Arrays.stream(m.distribuicao()).sum());
			System.out.printf(java.util.Locale.ROOT, "RESERVA %s media=%.3f brier=%.4f IC=[%.2f,%.2f]%n",
					m.estrategia(), m.mediaAcertos(), m.brier(), m.limiteInferior(), m.limiteSuperior());
		}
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
