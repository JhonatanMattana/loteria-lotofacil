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
						// The latest draw is public for the unauthenticated home page.
						.requestMatchers("/api/auth/**", "/swagger",
								"/api/swagger.json", "/swagger-ui/**",
								"/api/sorteio-lotofacil/buscar-ultimo-sorteio")
						.permitAll()
						.requestMatchers("/api/usuario", "/api/usuario/**").hasRole("ADMIN")
						.requestMatchers("/api/baixar-resultado/**").hasAnyRole("ADMIN", "IMPORTADOR")
						.requestMatchers("/api/ia/treinamento-avaliacao-lotofacil",
								"/api/ia/treinamento-avaliacao-lotofacil/**",
								"/api/ia/classificacao-lotofacil").hasAnyRole("ADMIN", "TREINADOR")
						.anyRequest().authenticated())
				.exceptionHandling(exceptions -> exceptions
						.accessDeniedHandler((request, response, e) -> {
							response.setStatus(HttpStatus.FORBIDDEN.value());
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							objectMapper.writeValue(response.getOutputStream(), Map.of("message", "Perfil sem permissão para esta operação."));
						})
						.authenticationEntryPoint(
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
