package br.com.loteria.ia.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO;

public class AnaliseEstatisticaLotofacilServiceTest {

	private final AnaliseEstatisticaLotofacilService service =
			new AnaliseEstatisticaLotofacilService((numero, inicio, fim, ganhador, filtro, ordenacao) -> List.of());

	@Test
	public void caudaExtremaPermanecePositiva() {
		var dados = new ArrayList<DezenaSorteioLotofacilDTO>();
		for (int i = 1; i <= 100; i++) adicionarConcurso(dados, i, dezenasDeUmAte(15));
		var valor = service.calcularEstatisticas(1, 100, dados).getFrequenciaDezenas().get(0).getPValorAjustado();
		double esperado = 50 * Math.pow(0.6, 100);
		assertEquals(esperado, valor, esperado * 1e-5);
	}

	@Test
	public void calculaEstatisticasSmileEInformaConcursosAusentes() {
		List<DezenaSorteioLotofacilDTO> dados = new ArrayList<>();
		adicionarConcurso(dados, 100, dezenasDeUmAte(15));
		adicionarConcurso(dados, 101, dezenasComUltimaTrocada(14, 16));
		adicionarConcurso(dados, 103, dezenasComUltimasTrocadas(13, 15, 16));

		AnaliseEstatisticaLotofacilDTO resultado = service.calcularEstatisticas(100, 103, dados);

		assertEquals(3, resultado.getTotalConcursos());
		assertEquals(1, resultado.getConcursosAusentes());
		assertEquals(Integer.valueOf(102), resultado.getExemplosConcursosAusentes().get(0));
		assertEquals(60.0, resultado.getProbabilidadeTeoricaDezena(), 0.0001);
		assertEquals(121.0, resultado.getMediaSoma(), 0.0001);
		assertEquals(1.0, resultado.getDesvioPadraoSoma(), 0.0001);

		AnaliseEstatisticaLotofacilDTO.FrequenciaDezenaDTO dezenaUm =
				resultado.getFrequenciaDezenas().get(0);
		assertEquals(1, dezenaUm.getDezena());
		assertEquals(3, dezenaUm.getOcorrencias());
		assertEquals(100.0, dezenaUm.getPercentualObservado(), 0.0001);
		assertTrue(dezenaUm.getPValorAjustado() >= 0 && dezenaUm.getPValorAjustado() <= 1);
	}

	@Test(expected = LoteriaException.class)
	public void interrompeAnaliseDeConcursoIncompleto() {
		List<DezenaSorteioLotofacilDTO> dados = new ArrayList<>();
		adicionarConcurso(dados, 100, dezenasDeUmAte(14));

		service.calcularEstatisticas(100, 100, dados);
	}

	private void adicionarConcurso(List<DezenaSorteioLotofacilDTO> destino, int numero, List<Integer> dezenas) {
		for (int dezena : dezenas) {
			DezenaSorteioLotofacilDTO item = new DezenaSorteioLotofacilDTO();
			item.setNumeroConcurso((short) numero);
			item.setDezena((byte) dezena);
			destino.add(item);
		}
	}

	private List<Integer> dezenasDeUmAte(int limite) {
		List<Integer> dezenas = new ArrayList<>();
		for (int dezena = 1; dezena <= limite; dezena++) {
			dezenas.add(dezena);
		}
		return dezenas;
	}

	private List<Integer> dezenasComUltimaTrocada(int limite, int dezenaAdicional) {
		List<Integer> dezenas = dezenasDeUmAte(limite);
		dezenas.add(dezenaAdicional);
		return dezenas;
	}

	private List<Integer> dezenasComUltimasTrocadas(int limite, int primeiraAdicional, int segundaAdicional) {
		List<Integer> dezenas = dezenasDeUmAte(limite);
		dezenas.add(primeiraAdicional);
		dezenas.add(segundaAdicional);
		return dezenas;
	}
}
