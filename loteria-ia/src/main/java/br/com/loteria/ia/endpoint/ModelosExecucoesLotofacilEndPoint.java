package br.com.loteria.ia.endpoint;

import java.security.Principal;

import br.com.loteria.ia.dto.ModelosExecucoesLotofacilDTO;
import br.com.loteria.ia.service.ModelosExecucoesLotofacilService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/modelos-execucoes-lotofacil")
public class ModelosExecucoesLotofacilEndPoint {

	private final ModelosExecucoesLotofacilService service;

	public ModelosExecucoesLotofacilEndPoint(ModelosExecucoesLotofacilService service) {
		this.service = service;
	}

	@GetMapping(value = "/{id}/previsoes", produces = "application/json")
	public String previsoes(@org.springframework.web.bind.annotation.PathVariable Long id, Principal principal) {
		return service.previsoes(principal.getName(), id);
	}

	@GetMapping
	public ResponseEntity<ModelosExecucoesLotofacilDTO> consultar(Principal principal) {
		return ResponseEntity.ok(service.consultar(principal.getName()));
	}
}
