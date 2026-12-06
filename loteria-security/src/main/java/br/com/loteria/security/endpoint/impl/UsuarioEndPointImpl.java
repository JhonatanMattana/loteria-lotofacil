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

	private final UsuarioService usuarioService;

	public UsuarioEndPointImpl(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping
	public ResponseEntity<UsuarioDTO> find(@RequestParam("usuario") String usuario) {
		Usuario usuarioConsultado = usuarioService.getUsuario(usuario);
		return ResponseEntity.ok(new UsuarioDTO(usuarioConsultado.getUsuario(), usuarioConsultado.getSenha()));
	}

	@GetMapping("/findbyid")
	public ResponseEntity<UsuarioDTO> findById(@RequestParam("id") Long id) {
		Usuario usuario = usuarioService.getById(id);
		return ResponseEntity.ok(new UsuarioDTO(usuario.getUsuario(), usuario.getSenha()));
	}

	@GetMapping("/findall")
	public ResponseEntity<List<UsuarioDTO>> findAll() {
		List<UsuarioDTO> dtos = usuarioService.findAll().stream()
				.map(usuario -> new UsuarioDTO(usuario.getUsuario(), usuario.getSenha()))
				.toList();
		return ResponseEntity.ok(dtos);
	}

	@PostMapping
	public ResponseEntity<UsuarioDTO> criarNovo(@Valid @NotNull @RequestBody UsuarioDTO usuario) {
		Usuario criado = usuarioService.criarNovo(usuario);
		return ResponseEntity.ok(new UsuarioDTO(criado.getUsuario(), criado.getSenha()));
	}

	@DeleteMapping("/{usuario}")
	public ResponseEntity<Void> deletar(@PathVariable @Valid @NotEmpty String usuario) {
		usuarioService.deletar(usuario);
		return ResponseEntity.noContent().build();
	}
}
