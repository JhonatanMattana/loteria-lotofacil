package br.com.loteria.security.endpoint.impl;

import java.util.List;

import br.com.loteria.security.dto.UsuarioDTO;
import br.com.loteria.security.entidade.Usuario;
import br.com.loteria.security.service.UsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/usuario")
public class UsuarioEndPointImpl {

	public record UsuarioResposta(String usuario) {}

	private final UsuarioService usuarioService;

	public UsuarioEndPointImpl(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping
	public ResponseEntity<UsuarioResposta> find(@RequestParam("usuario") String usuario) {
		Usuario usuarioConsultado = usuarioService.getUsuario(usuario);
		return ResponseEntity.ok(new UsuarioResposta(usuarioConsultado.getUsuario()));
	}

	@GetMapping("/findbyid")
	public ResponseEntity<UsuarioResposta> findById(@RequestParam("id") Long id) {
		Usuario usuario = usuarioService.getById(id);
		return ResponseEntity.ok(new UsuarioResposta(usuario.getUsuario()));
	}

	@GetMapping("/findall")
	public ResponseEntity<List<UsuarioResposta>> findAll() {
		List<UsuarioResposta> dtos = usuarioService.findAll().stream()
				.map(usuario -> new UsuarioResposta(usuario.getUsuario()))
				.toList();
		return ResponseEntity.ok(dtos);
	}

	@PostMapping
	public ResponseEntity<UsuarioResposta> criarNovo(@Valid @NotNull @RequestBody UsuarioDTO usuario) {
		Usuario criado = usuarioService.criarNovo(usuario);
		return ResponseEntity.ok(new UsuarioResposta(criado.getUsuario()));
	}

	@DeleteMapping("/{usuario}")
	public ResponseEntity<Void> deletar(@PathVariable @Valid @NotEmpty String usuario) {
		usuarioService.deletar(usuario);
		return ResponseEntity.noContent().build();
	}
}
