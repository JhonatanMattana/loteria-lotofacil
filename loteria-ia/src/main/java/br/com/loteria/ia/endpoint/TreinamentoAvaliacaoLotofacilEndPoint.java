package br.com.loteria.ia.endpoint;

import java.security.Principal;

import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.service.ModelosExecucoesLotofacilService;
import br.com.loteria.ia.service.local.TreinamentoAvaliacaoLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/treinamento-avaliacao-lotofacil")
public class TreinamentoAvaliacaoLotofacilEndPoint {

	private final TreinamentoAvaliacaoLotofacilServiceLocal service;
	private final ModelosExecucoesLotofacilService modelosExecucoesService;

	public TreinamentoAvaliacaoLotofacilEndPoint(
			TreinamentoAvaliacaoLotofacilServiceLocal service,
			ModelosExecucoesLotofacilService modelosExecucoesService) {
		this.service = service;
		this.modelosExecucoesService = modelosExecucoesService;
	}

	@PostMapping
	public ResponseEntity<TreinamentoAvaliacaoLotofacilDTO> avaliar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte,
			Principal principal) {
		TreinamentoAvaliacaoLotofacilDTO resultado = service.avaliar(concursoDe, concursoAte);
		modelosExecucoesService.registrar(principal.getName(), resultado);
		return ResponseEntity.ok(resultado);
	}
}
