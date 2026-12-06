package br.com.loteria.ia.endpoint;

import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO;
import br.com.loteria.ia.service.local.RegressaoTendenciasLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/regressao-tendencias-lotofacil")
public class RegressaoTendenciasLotofacilEndPoint {

	private final RegressaoTendenciasLotofacilServiceLocal service;

	public RegressaoTendenciasLotofacilEndPoint(RegressaoTendenciasLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<RegressaoTendenciasLotofacilDTO> analisar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte) {
		return ResponseEntity.ok(service.analisar(concursoDe, concursoAte));
	}
}
