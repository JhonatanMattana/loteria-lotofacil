package br.com.loteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.List;

import br.com.loteria.security.dto.UsuarioDTO;
import br.com.loteria.security.endpoint.impl.UsuarioEndPointImpl;
import br.com.loteria.security.entidade.Usuario;
import br.com.loteria.security.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class UsuarioRespostaTest {
    @Test
    void respostasPublicamSomenteNomeDeUsuario() throws Exception {
        var mapper = new ObjectMapper();
        var servico = mock(UsuarioService.class);
        var endpoint = new UsuarioEndPointImpl(servico);
        var entrada = new UsuarioDTO("teste", "valor-sintetico");
        var usuario = new Usuario();
        usuario.setUsuario(entrada.getUsuario());
        usuario.setSenha(entrada.getSenha());
        when(servico.getUsuario("teste")).thenReturn(usuario);
        when(servico.getById(1L)).thenReturn(usuario);
        when(servico.criarNovo(entrada)).thenReturn(usuario);
        when(servico.findAll()).thenReturn(List.of(usuario));

        String esperado = "{\"usuario\":\"teste\"}";
        assertEquals(esperado, mapper.writeValueAsString(endpoint.find("teste").getBody()));
        assertEquals(esperado, mapper.writeValueAsString(endpoint.findById(1L).getBody()));
        assertEquals(esperado, mapper.writeValueAsString(endpoint.criarNovo(entrada).getBody()));
        assertEquals("[" + esperado + "]", mapper.writeValueAsString(endpoint.findAll().getBody()));
    }
}
