package br.com.loteria.ia.endpoint;

import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO;
import br.com.loteria.ia.service.local.AgrupamentoPadroesLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/agrupamento-padroes-lotofacil")
public class AgrupamentoPadroesLotofacilEndPoint {

	private final AgrupamentoPadroesLotofacilServiceLocal service;

	public AgrupamentoPadroesLotofacilEndPoint(AgrupamentoPadroesLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<AgrupamentoPadroesLotofacilDTO> agrupar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte,
			@RequestParam Integer quantidadeClusters) {
		return ResponseEntity.ok(service.agrupar(concursoDe, concursoAte, quantidadeClusters));
	}
}
