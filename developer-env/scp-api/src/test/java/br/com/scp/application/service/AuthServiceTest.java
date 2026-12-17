package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private TokenProvider tokenProvider;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(
                usuarioRepository, funcionarioRepository, passwordHasher, tokenProvider, FIXED_CLOCK);
    }

    @Test
    void deveAutenticarUsuarioAtivoEAtualizarUltimoAcesso() {
        Usuario usuario = criarUsuario(1L, 10L, true);
        Funcionario funcionario = criarFuncionario(10L, true);

        when(usuarioRepository.findByLogin("ana.souza")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("123456", "salt", "hash")).thenReturn(true);
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.of(funcionario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tokenProvider.generateToken(usuario)).thenReturn("jwt-token");

        LoginResponse response = service.login(new LoginRequest(" ana.souza ", "123456"));

        assertEquals("jwt-token", response.token());
        assertEquals(1L, response.usuarioId());
        assertEquals(10L, response.funcionarioId());
        assertEquals("Ana Souza", response.nome());
        assertEquals(LocalDateTime.now(FIXED_CLOCK), usuario.getUltimoAcesso());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveLancarUnauthorizedQuandoLoginNaoExistir() {
        when(usuarioRepository.findByLogin("desconhecido")).thenReturn(Optional.empty());
        LoginRequest request = new LoginRequest("desconhecido", "123456");

        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }

    @Test
    void deveLancarUnauthorizedQuandoUsuarioInativo() {
        Usuario usuario = criarUsuario(1L, 10L, false);
        when(usuarioRepository.findByLogin("ana.souza")).thenReturn(Optional.of(usuario));
        LoginRequest request = new LoginRequest("ana.souza", "123456");

        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }

    @Test
    void deveLancarUnauthorizedQuandoSenhaIncorreta() {
        Usuario usuario = criarUsuario(1L, 10L, true);
        when(usuarioRepository.findByLogin("ana.souza")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("errada", "salt", "hash")).thenReturn(false);
        LoginRequest request = new LoginRequest("ana.souza", "errada");

        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }

    @Test
    void deveLancarUnauthorizedQuandoFuncionarioInativoOuAusente() {
        Usuario usuario = criarUsuario(1L, 10L, true);
        when(usuarioRepository.findByLogin("ana.souza")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("123456", "salt", "hash")).thenReturn(true);
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.of(criarFuncionario(10L, false)));
        LoginRequest request = new LoginRequest("ana.souza", "123456");

        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }

    @Test
    void devePermitirProprioUsuarioOuRhRedefinirSenha() {
        Usuario usuario = criarUsuario(1L, 10L, true);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordHasher.generateSalt()).thenReturn("novoSalt");
        when(passwordHasher.hash("NovaSenha123", "novoSalt")).thenReturn("novoHash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse respProprio = service.redefinirSenha(
                1L, 1L, PerfilAcesso.FUNCIONARIO, new RedefinirSenhaRequest("NovaSenha123"));
        UsuarioResponse respRh = service.redefinirSenha(
                1L, 99L, PerfilAcesso.RH, new RedefinirSenhaRequest("NovaSenha123"));

        assertEquals(1L, respProprio.id());
        assertEquals(1L, respRh.id());
        assertEquals("novoHash", usuario.getSenhaHash());
        assertEquals("novoSalt", usuario.getSalt());
    }

    @Test
    void deveProibirOutroUsuarioComumDeRedefinirSenha() {
        RedefinirSenhaRequest request = new RedefinirSenhaRequest("NovaSenha123");

        assertThrows(ForbiddenException.class, () ->
                service.redefinirSenha(1L, 2L, PerfilAcesso.GESTOR, request));
    }

    @Test
    void deveObterUsuarioAtualOuLancarNotFound() {
        Usuario usuario = criarUsuario(1L, 10L, true);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        UsuarioResponse response = service.obterUsuarioAtual(1L);

        assertEquals("ana.souza", response.login());
        assertThrows(ResourceNotFoundException.class, () -> service.obterUsuarioAtual(2L));
    }

    private Usuario criarUsuario(Long id, Long funcionarioId, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setFuncionarioId(funcionarioId);
        usuario.setLogin("ana.souza");
        usuario.setSenhaHash("hash");
        usuario.setSalt("salt");
        usuario.setPerfil(PerfilAcesso.FUNCIONARIO);
        usuario.setAtivo(ativo);
        return usuario;
    }

    private Funcionario criarFuncionario(Long id, boolean ativo) {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(id);
        funcionario.setNome("Ana Souza");
        funcionario.setAtivo(ativo);
        return funcionario;
    }
}
