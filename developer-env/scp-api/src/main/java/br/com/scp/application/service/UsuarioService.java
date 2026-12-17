package br.com.scp.application.service;

import br.com.scp.application.dto.UsuarioRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.port.PasswordHasher;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.DuplicateResourceException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.util.List;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PasswordHasher passwordHasher;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.passwordHasher = passwordHasher;
    }

    public UsuarioResponse criar(UsuarioRequest request) {
        String login = request.login().trim().toLowerCase();
        if (usuarioRepository.existsByLogin(login)) {
            throw new DuplicateResourceException("Já existe usuário com o login: " + login);
        }
        if (usuarioRepository.existsByFuncionarioId(request.funcionarioId())) {
            throw new DuplicateResourceException("O funcionário já possui usuário cadastrado.");
        }
        Funcionario funcionario = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));

        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hash(request.senha(), salt);

        Usuario usuario = new Usuario();
        usuario.setFuncionarioId(funcionario.getId());
        usuario.setLogin(login);
        usuario.setSenhaHash(hash);
        usuario.setSalt(salt);
        usuario.setPerfil(request.perfil());
        usuario.setAtivo(Boolean.TRUE);
        Usuario salvo = usuarioRepository.save(usuario);
        if (funcionario.getPerfil() != request.perfil()) {
            funcionario.setPerfil(request.perfil());
            funcionarioRepository.save(funcionario);
        }
        return UsuarioResponse.fromDomain(salvo);
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::fromDomain)
                .toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
        return UsuarioResponse.fromDomain(usuario);
    }

    public UsuarioResponse inativar(Long id, Long usuarioLogadoId) {
        if (id.equals(usuarioLogadoId)) {
            throw new BusinessRuleException("Não é possível inativar a própria conta.");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
        usuario.inativar();
        return UsuarioResponse.fromDomain(usuarioRepository.save(usuario));
    }
}