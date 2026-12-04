package br.com.loteria.config;

import java.util.Map;

import br.com.loteria.exception.CredenciaisInvalidasException;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.response.ApiErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(LoteriaException.class)
	public ResponseEntity<ApiErrorResponse> tratarLoteriaException(LoteriaException exception) {
		ApiErrorResponse error = new ApiErrorResponse(
				exception.getMessage(),
				exception.getErrorCode(),
				exception.getStatus().getDescicao());
		return ResponseEntity.status(exception.getStatus().getStatusCode()).body(error);
	}

	@ExceptionHandler({BadCredentialsException.class, CredenciaisInvalidasException.class})
	public ResponseEntity<Map<String, String>> tratarCredenciaisInvalidas(RuntimeException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("erro", exception.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> tratarBodyInvalido(MethodArgumentNotValidException exception) {
		String mensagem = exception.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(FieldError::getDefaultMessage)
				.orElse("Dados inválidos");
		return ResponseEntity.badRequest().body(Map.of("erro", mensagem));
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<Map<String, String>> tratarParametroInvalido(ConstraintViolationException exception) {
		return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
	}
}
