package br.com.loteria.security.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.loteria.security.entidade.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

class AuthFilterTest {

	@Test
	void issuesARenewedTokenAfterAnAuthenticatedRequest() throws Exception {
		AuthService authService = org.mockito.Mockito.mock(AuthService.class);
		Usuario usuario = new Usuario();
		usuario.setUsuario("usuario-teste");
		when(authService.validarToken("token-atual")).thenReturn(usuario);
		AuthFilter filter = new AuthFilter(authService, new ObjectMapper());

		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setServletPath("/api/teste/protegido");
		request.addHeader("Authorization", "Bearer token-atual");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		String tokenRenovado = response.getHeader("X-Auth-Token");
		assertNotNull(tokenRenovado);
		assertEquals("usuario-teste", TokenService.validarToken(tokenRenovado));
		verify(authService).validarToken("token-atual");
	}
}
