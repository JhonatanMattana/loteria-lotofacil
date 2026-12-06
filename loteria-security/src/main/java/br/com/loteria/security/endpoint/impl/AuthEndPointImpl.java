package br.com.loteria.security.endpoint.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import br.com.loteria.exception.CredenciaisInvalidasException;
import br.com.loteria.security.dto.LoginDTO;
import br.com.loteria.security.dto.TokenDTO;
import br.com.loteria.security.entidade.Usuario;
import br.com.loteria.security.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthEndPointImpl {

	private static final Logger LOGGER = Logger.getLogger(AuthEndPointImpl.class.getName());

	private final AuthService authService;

	public AuthEndPointImpl(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginDTO loginDTO) {
		try {
			LOGGER.log(Level.INFO, "Tentativa de login para usuário: {0}", loginDTO.getUsuario());
			TokenDTO tokenDTO = authService.autenticar(loginDTO);
			LOGGER.log(Level.INFO, "Login realizado com sucesso para: {0}", loginDTO.getUsuario());
			return ResponseEntity.ok(tokenDTO);
		} catch (CredenciaisInvalidasException | BadCredentialsException e) {
			LOGGER.log(Level.WARNING, "Login falhou: {0}", e.getMessage());
			return respostaErro(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
		} catch (IllegalArgumentException e) {
			LOGGER.log(Level.WARNING, "Dados inválidos: {0}", e.getMessage());
			return respostaErro(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@GetMapping("/validar")
	public ResponseEntity<?> validarToken(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return respostaErro(HttpStatus.UNAUTHORIZED, "Token ausente");
		}

		try {
			String token = authHeader.substring("Bearer ".length());
			Usuario usuario = authService.validarToken(token);
			Map<String, Object> resposta = new HashMap<>();
			resposta.put("valido", true);
			resposta.put("usuario", usuario.getUsuario());
			resposta.put("senha", usuario.getSenha());
			resposta.put("id", usuario.getId());
			return ResponseEntity.ok(resposta);
		} catch (BadCredentialsException e) {
			return respostaErro(HttpStatus.UNAUTHORIZED, e.getMessage());
		}
	}

	private ResponseEntity<Map<String, String>> respostaErro(HttpStatus status, String mensagem) {
		Map<String, String> erro = new HashMap<>();
		erro.put("erro", mensagem);
		erro.put("timestamp", String.valueOf(System.currentTimeMillis()));
		return ResponseEntity.status(status).body(erro);
	}
}
