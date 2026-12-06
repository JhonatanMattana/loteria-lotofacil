package br.com.loteria.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.loteria.security.service.AuthFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.Map;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, AuthFilter authFilter,
			ObjectMapper objectMapper) throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authorize -> authorize
						// These read-only endpoints expose public lottery results.
						.requestMatchers("/api/auth/**", "/api/teste/nao-protegido", "/swagger",
								"/api/swagger.json", "/swagger-ui/**",
								"/api/ia/regressao-tendencias-lotofacil",
								"/api/ia/classificacao-lotofacil",
								"/api/sorteio-lotofacil/buscar-ultimo-sorteio")
						.permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(
						(request, response, exception) -> escreverErro(response, objectMapper, "Token ausente")))
				.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
	}

	@Bean
	FilterRegistrationBean<AuthFilter> authFilterRegistration(AuthFilter authFilter) {
		FilterRegistrationBean<AuthFilter> registration = new FilterRegistrationBean<>(authFilter);
		registration.setEnabled(false);
		return registration;
	}

	private void escreverErro(HttpServletResponse response, ObjectMapper objectMapper, String mensagem)
			throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(response.getOutputStream(), Map.of("erro", mensagem));
	}
}
