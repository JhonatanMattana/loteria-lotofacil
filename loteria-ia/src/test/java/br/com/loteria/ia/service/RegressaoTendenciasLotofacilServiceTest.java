package br.com.loteria.ia.service;

import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO;
import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO.TendenciaDezenaDTO;

public class RegressaoTendenciasLotofacilServiceTest {

	private final RegressaoTendenciasLotofacilService service =
			new RegressaoTendenciasLotofacilService((numero, inicio, fim, ganhador, filtro, ordenacao) -> List.of());

	@Test
	public void identificaTendenciasOpostasComRegressaoSmile() {
		List<DezenaSorteioLotofacilDTO> dados = new ArrayList<>();
		for (int concurso = 1; concurso <= 100; concurso++) {
			int primeiraDezena = concurso <= 50 ? 1 : 2;
			for (int dezena = primeiraDezena; dezena < primeiraDezena + 15; dezena++) {
				DezenaSorteioLotofacilDTO item = new DezenaSorteioLotofacilDTO();
				item.setNumeroConcurso((short) concurso);
				item.setDezena((byte) dezena);
				dados.add(item);
			}
		}

		RegressaoTendenciasLotofacilDTO resultado = service.calcularTendencias(1, 100, dados);

		TendenciaDezenaDTO decrescente = resultado.getTendencias().stream()
				.filter(item -> item.getDezena() == 1).findFirst().orElseThrow();
		TendenciaDezenaDTO crescente = resultado.getTendencias().stream()
				.filter(item -> item.getDezena() == 16).findFirst().orElseThrow();
		assertTrue(decrescente.getVariacaoPor100Concursos() < 0);
		assertTrue(decrescente.getLimiteSuperior() < 0);
		assertTrue(crescente.getLimiteInferior() > 0);
		assertTrue(resultado.getTendencias().stream().anyMatch(t -> "Inconclusiva".equals(t.getClassificacao())));
		assertTrue(crescente.getVariacaoPor100Concursos() > 0);
		assertTrue(decrescente.getrQuadrado() > 0);
		assertTrue(crescente.getrQuadrado() > 0);
		assertTrue(resultado.getTotalConcursos() == 100);
	}
}
