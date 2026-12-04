package br.com.loteria.ia.endpoint;

import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO;
import br.com.loteria.ia.service.local.AnaliseEstatisticaLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/analise-estatistica-lotofacil")
public class AnaliseEstatisticaLotofacilEndPoint {

	private final AnaliseEstatisticaLotofacilServiceLocal service;

	public AnaliseEstatisticaLotofacilEndPoint(AnaliseEstatisticaLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<AnaliseEstatisticaLotofacilDTO> analisar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte) {
		return ResponseEntity.ok(service.analisar(concursoDe, concursoAte));
	}
}
