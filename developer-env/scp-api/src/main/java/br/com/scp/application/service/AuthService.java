package br.com.scp.application.service;

import br.com.scp.application.dto.LoginRequest;
import br.com.scp.application.dto.LoginResponse;
import br.com.scp.application.dto.RedefinirSenhaRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.port.PasswordHasher;
import br.com.scp.application.port.TokenProvider;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.exception.UnauthorizedException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDateTime;

public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public AuthService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider,
            AuditoriaService auditoriaService,
            Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByLogin(request.login().trim())
                .orElseThrow(() -> new UnauthorizedException("Login ou senha inválidos."));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new UnauthorizedException("Usuário inativo.");
        }
        if (!passwordHasher.matches(request.senha(), usuario.getSalt(), usuario.getSenhaHash())) {
            throw new UnauthorizedException("Login ou senha inválidos.");
        }

        Funcionario funcionario = funcionarioRepository.findById(usuario.getFuncionarioId())
                .orElseThrow(() -> new UnauthorizedException("Funcionário vinculado não encontrado."));
        if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
            throw new UnauthorizedException("Funcionário inativo.");
        }

        usuario.registrarAcesso(LocalDateTime.now(clock));
        usuarioRepository.save(usuario);

        String token = tokenProvider.generateToken(usuario);
        return new LoginResponse(
                token,
                usuario.getId(),
                usuario.getFuncionarioId(),
                usuario.getLogin(),
                funcionario.getNome(),
                usuario.getPerfil()
        );
    }

    public UsuarioResponse redefinirSenha(
            Long usuarioAlvoId,
            Long usuarioLogadoId,
            PerfilAcesso perfilLogado,
            RedefinirSenhaRequest request) {
        if (!usuarioAlvoId.equals(usuarioLogadoId) && perfilLogado != PerfilAcesso.RH) {
            throw new ForbiddenException("Apenas o próprio usuário ou o RH pode redefinir a senha.");
        }
        Usuario usuario = usuarioRepository.findById(usuarioAlvoId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioAlvoId));
        String novoSalt = passwordHasher.generateSalt();
        String novoHash = passwordHasher.hash(request.novaSenha(), novoSalt);
        usuario.redefinirSenha(novoHash, novoSalt);
        Usuario salvo = usuarioRepository.save(usuario);

        auditoriaService.registrar(
                usuarioLogadoId,
                usuario.getFuncionarioId(),
                "USUARIO",
                "senha_hash",
                "[PROTEGIDO]",
                "[REDEFINIDA]",
                "Redefinição de senha"
        );
        return UsuarioResponse.fromDomain(salvo);
    }

    public UsuarioResponse obterUsuarioAtual(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));
        return UsuarioResponse.fromDomain(usuario);
    }
}
