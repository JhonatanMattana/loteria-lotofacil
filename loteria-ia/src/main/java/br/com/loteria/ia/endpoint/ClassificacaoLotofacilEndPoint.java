package br.com.loteria.ia.endpoint;

import br.com.loteria.ia.dto.ClassificacaoLotofacilDTO;
import br.com.loteria.ia.service.local.ClassificacaoLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia/classificacao-lotofacil")
public class ClassificacaoLotofacilEndPoint {

	private final ClassificacaoLotofacilServiceLocal service;

	public ClassificacaoLotofacilEndPoint(ClassificacaoLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<ClassificacaoLotofacilDTO> classificar(
			@RequestParam Integer concursoDe,
			@RequestParam Integer concursoAte) {
		return ResponseEntity.ok(service.classificar(concursoDe, concursoAte));
	}
}
