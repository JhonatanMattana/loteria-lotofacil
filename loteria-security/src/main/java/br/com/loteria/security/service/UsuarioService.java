package br.com.loteria.security.service;

import java.util.List;
import java.util.Optional;

import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.security.dto.UsuarioDTO;
import br.com.loteria.security.entidade.Usuario;
import br.com.loteria.security.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario getUsuario(String usuario) {
    	Optional<Usuario> usuarioOpt = usuarioRepository.findByUsuario(usuario);
    	if (!usuarioOpt.isPresent()) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        return usuarioOpt.get();
    }
    
    public Usuario getById(Long idUsuario) {
    	Optional<Usuario> usuaruoOptional = usuarioRepository.findById(idUsuario);
    	return usuaruoOptional.orElseThrow();
    }
    
    public List<Usuario> findAll() {
    	return usuarioRepository.findAll();
    }


    public Usuario criarNovo(UsuarioDTO usuario) {
        if (usuarioRepository.existsByUsuario(usuario.getUsuario())) {
            throw new IllegalArgumentException("Usuário já existe");
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setUsuario(usuario.getUsuario());
        novoUsuario.setSenha(usuario.getSenha());

        return usuarioRepository.save(novoUsuario);
    }
    
    public void deletar(String usuario) {
    	if (!usuarioRepository.existsByUsuario(usuario)) {
            throw new LoteriaException("Usuário não cadastrado no Sistema!!!", HttpErrorStatusEnum.NOT_FOUND);
        }
    	
    	Usuario usuarioEncontrado = usuarioRepository.findByUsuario(usuario).get();
    	
    	usuarioRepository.deletarUsuario(usuarioEncontrado.getId());
    }

}
