package br.com.scp.application.service;

import br.com.scp.application.dto.UsuarioRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.port.PasswordHasher;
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
    private final AuditoriaService auditoriaService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher,
            AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.passwordHasher = passwordHasher;
        this.auditoriaService = auditoriaService;
    }

    public UsuarioResponse criar(UsuarioRequest request, Long usuarioLogadoId) {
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

        Usuario usuario = new Usuario(
                null,
                funcionario.getId(),
                login,
                hash,
                salt,
                request.perfil(),
                Boolean.TRUE,
                null
        );
        Usuario salvo = usuarioRepository.save(usuario);
        if (funcionario.getPerfil() != request.perfil()) {
            funcionario.setPerfil(request.perfil());
            funcionarioRepository.save(funcionario);
        }

        auditoriaService.registrar(
                usuarioLogadoId,
                funcionario.getId(),
                "USUARIO",
                "criacao",
                null,
                login + " (" + request.perfil() + ")",
                "Cadastro de usuário"
        );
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
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
        usuario.inativar();
        Usuario salvo = usuarioRepository.save(usuario);
        auditoriaService.registrar(
                usuarioLogadoId,
                usuario.getFuncionarioId(),
                "USUARIO",
                "ativo",
                "true",
                "false",
                "Inativação de usuário"
        );
        return UsuarioResponse.fromDomain(salvo);
    }
}
