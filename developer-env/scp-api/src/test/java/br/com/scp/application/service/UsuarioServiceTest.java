package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.application.dto.UsuarioRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.port.PasswordHasher;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.DuplicateResourceException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private UsuarioService service;

    @Test
    void deveCriarUsuarioESincronizarPerfilDoFuncionarioQuandoDiferente() {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(10L);
        funcionario.setPerfil(PerfilAcesso.FUNCIONARIO);

        when(usuarioRepository.existsByLogin("ana.souza")).thenReturn(false);
        when(usuarioRepository.existsByFuncionarioId(10L)).thenReturn(false);
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.of(funcionario));
        when(passwordHasher.generateSalt()).thenReturn("salt");
        when(passwordHasher.hash("123456", "salt")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UsuarioResponse response = service.criar(
                new UsuarioRequest(10L, " ANA.SOUZA ", "123456", PerfilAcesso.GESTOR));

        assertEquals(1L, response.id());
        assertEquals("ana.souza", response.login());
        assertEquals(PerfilAcesso.GESTOR, funcionario.getPerfil());
        verify(funcionarioRepository).save(funcionario);
    }

    @Test
    void deveRejeitarLoginOuFuncionarioDuplicadoOuFuncionarioInexistente() {
        UsuarioRequest request = new UsuarioRequest(10L, "ana.souza", "123456", PerfilAcesso.FUNCIONARIO);

        when(usuarioRepository.existsByLogin("ana.souza")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.criar(request));

        when(usuarioRepository.existsByLogin("ana.souza")).thenReturn(false);
        when(usuarioRepository.existsByFuncionarioId(10L)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.criar(request));

        when(usuarioRepository.existsByFuncionarioId(10L)).thenReturn(false);
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.criar(request));
    }

    @Test
    void deveListarEBuscarPorId() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("ana.souza");
        usuario.setPerfil(PerfilAcesso.FUNCIONARIO);
        usuario.setAtivo(true);

        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(1, service.listar().size());
        assertEquals("ana.souza", service.buscarPorId(1L).login());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveInativarUsuarioEImpedirAutoInativacao() {
        assertThrows(BusinessRuleException.class, () -> service.inativar(1L, 1L));

        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setAtivo(true);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse response = service.inativar(2L, 1L);

        assertFalse(response.ativo());
    }
}
