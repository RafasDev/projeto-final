package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.application.dto.FuncionarioRequest;
import br.com.scp.application.dto.FuncionarioResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.DuplicateResourceException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private JornadaRepository jornadaRepository;
    @Mock
    private BancoHorasRepository bancoHorasRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private FuncionarioService service;

    @Test
    void deveCriarFuncionarioECriarBancoDeHorasInicial() {
        FuncionarioRequest request = criarRequest(" MAT-001 ", "ANA@SCP.LOCAL", null, null);
        when(funcionarioRepository.existsByMatricula("MAT-001")).thenReturn(false);
        when(funcionarioRepository.existsByEmail("ana@scp.local")).thenReturn(false);
        when(jornadaRepository.existsById(10L)).thenReturn(true);
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(inv -> {
            Funcionario f = inv.getArgument(0);
            f.setId(1L);
            return f;
        });

        FuncionarioResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("MAT-001", response.matricula());
        assertEquals("ana@scp.local", response.email());
        assertTrue(response.ativo());
        verify(bancoHorasRepository).save(any(BancoHoras.class));
    }

    @Test
    void deveRejeitarMatriculaOuEmailDuplicadoNaCriacao() {
        FuncionarioRequest request = criarRequest("MAT-001", "ana@scp.local", true, null);
        when(funcionarioRepository.existsByMatricula("MAT-001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.criar(request));

        when(funcionarioRepository.existsByMatricula("MAT-001")).thenReturn(false);
        when(funcionarioRepository.existsByEmail("ana@scp.local")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.criar(request));
    }

    @Test
    void deveListarEBuscarPorId() {
        Funcionario f = criarFuncionario(1L);
        when(funcionarioRepository.findAll()).thenReturn(List.of(f));
        when(funcionarioRepository.findById(1L)).thenReturn(Optional.of(f));
        when(funcionarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(1, service.listar().size());
        assertEquals("MAT-001", service.buscarPorId(1L).matricula());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarFuncionarioESincronizarUsuarioVinculado() {
        Funcionario existente = criarFuncionario(1L);
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        usuario.setPerfil(PerfilAcesso.FUNCIONARIO);
        usuario.setAtivo(true);

        FuncionarioRequest request = new FuncionarioRequest(
                "MAT-002", "Ana Atualizada", "nova@scp.local", "Tech Lead",
                PerfilAcesso.GESTOR, FormaCompensacao.PAGAMENTO, false, 10L, null);

        when(funcionarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(funcionarioRepository.existsByMatricula("MAT-002")).thenReturn(false);
        when(funcionarioRepository.existsByEmail("nova@scp.local")).thenReturn(false);
        when(jornadaRepository.existsById(10L)).thenReturn(true);
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findByFuncionarioId(1L)).thenReturn(Optional.of(usuario));

        FuncionarioResponse response = service.atualizar(1L, request);

        assertEquals(PerfilAcesso.GESTOR, response.perfil());
        assertFalse(response.ativo());
        assertEquals(PerfilAcesso.GESTOR, usuario.getPerfil());
        assertFalse(usuario.getAtivo());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveImpedirAutoGestaoNaAtualizacao() {
        Funcionario existente = criarFuncionario(1L);
        FuncionarioRequest request = criarRequest("MAT-001", "ana@scp.local", true, 1L);
        when(funcionarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(jornadaRepository.existsById(10L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.atualizar(1L, request));
    }

    @Test
    void deveInativarFuncionarioEUsuarioVinculadoEImpedirAutoInativacao() {
        assertThrows(BusinessRuleException.class, () -> service.inativar(1L, 1L));

        Funcionario f = criarFuncionario(2L);
        Usuario usuario = new Usuario();
        usuario.setAtivo(true);
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(f));
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findByFuncionarioId(2L)).thenReturn(Optional.of(usuario));

        FuncionarioResponse response = service.inativar(2L, 1L);

        assertFalse(response.ativo());
        assertFalse(usuario.getAtivo());
        verify(usuarioRepository).save(usuario);
    }

    private FuncionarioRequest criarRequest(String matricula, String email, Boolean ativo, Long gestorId) {
        return new FuncionarioRequest(
                matricula, "Ana Souza", email, "Dev",
                PerfilAcesso.FUNCIONARIO, FormaCompensacao.BANCO_DE_HORAS, ativo, 10L, gestorId);
    }

    private Funcionario criarFuncionario(Long id) {
        Funcionario f = new Funcionario();
        f.setId(id);
        f.setMatricula("MAT-001");
        f.setNome("Ana Souza");
        f.setEmail("ana@scp.local");
        f.setCargo("Dev");
        f.setPerfil(PerfilAcesso.FUNCIONARIO);
        f.setFormaCompensacao(FormaCompensacao.BANCO_DE_HORAS);
        f.setAtivo(true);
        f.setJornadaId(10L);
        return f;
    }
}
