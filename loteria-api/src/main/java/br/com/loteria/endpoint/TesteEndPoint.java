package br.com.loteria.endpoint;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teste")
public class TesteEndPoint {

	@GetMapping("/protegido")
	public ResponseEntity<String> endPointProtegido(Principal principal) {
		return ResponseEntity.ok("Olá " + principal.getName() + ", você está autenticado!");
	}

	@GetMapping("/nao-protegido")
	public ResponseEntity<String> endPointNaoProtegido() {
		return ResponseEntity.ok("Você não está autenticado! ");
	}
}
