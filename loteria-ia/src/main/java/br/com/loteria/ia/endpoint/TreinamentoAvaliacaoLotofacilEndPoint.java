package br.com.loteria.ia.endpoint;

import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.service.local.TreinamentoAvaliacaoLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/treinamento-avaliacao-lotofacil")
public class TreinamentoAvaliacaoLotofacilEndPoint {

	private final TreinamentoAvaliacaoLotofacilServiceLocal service;

	public TreinamentoAvaliacaoLotofacilEndPoint(TreinamentoAvaliacaoLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<TreinamentoAvaliacaoLotofacilDTO> avaliar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte) {
		return ResponseEntity.ok(service.avaliar(concursoDe, concursoAte));
	}
}
