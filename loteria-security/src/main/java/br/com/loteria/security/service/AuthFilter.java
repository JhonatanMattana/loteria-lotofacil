package br.com.loteria.security.service;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;

import br.com.loteria.security.entidade.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthFilter extends OncePerRequestFilter {

	@Value("${loteria.acesso.administradores:}")
	private List<String> administradores = List.of();
	@Value("${loteria.acesso.importadores:}")
	private List<String> importadores = List.of();
	@Value("${loteria.acesso.treinadores:}")
	private List<String> treinadores = List.of();

	private final AuthService authService;
	private final ObjectMapper objectMapper;

	public AuthFilter(AuthService authService, ObjectMapper objectMapper) {
		this.authService = authService;
		this.objectMapper = objectMapper;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getServletPath();
		// The latest draw is public data used by the unauthenticated home page.
		return path.startsWith("/api/auth/")
				|| path.equals("/api/sorteio-lotofacil/buscar-ultimo-sorteio");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			chain.doFilter(request, response);
			return;
		}

		Usuario usuario;
		try {
			String token = authHeader.substring("Bearer ".length());
			usuario = authService.validarToken(token);
		} catch (BadCredentialsException e) {
			SecurityContextHolder.clearContext();
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			objectMapper.writeValue(response.getOutputStream(), Map.of("erro", e.getMessage()));
			return;
		}

		var papeis = new ArrayList<SimpleGrantedAuthority>();
		papeis.add(new SimpleGrantedAuthority("ROLE_USER"));
		String login = usuario.getUsuario();
		if (administradores.contains(login)) papeis.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
		if (importadores.contains(login)) papeis.add(new SimpleGrantedAuthority("ROLE_IMPORTADOR"));
		if (treinadores.contains(login)) papeis.add(new SimpleGrantedAuthority("ROLE_TREINADOR"));
		UsernamePasswordAuthenticationToken authentication =
				new UsernamePasswordAuthenticationToken(usuario.getUsuario(), null,
						papeis);
		authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		response.setHeader("X-Auth-Token", TokenService.gerarToken(usuario.getUsuario()));
		chain.doFilter(request, response);
	}
}
