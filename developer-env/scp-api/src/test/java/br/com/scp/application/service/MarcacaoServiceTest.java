package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.application.dto.MarcacaoComprovanteResponse;
import br.com.scp.application.dto.MarcacaoRequest;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarcacaoServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-10T11:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    private static final Long FUNCIONARIO_ID = 1L;

    @Mock
    private MarcacaoRepository marcacaoRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private ApuracaoDiariaService apuracaoDiariaService;

    private MarcacaoService service;

    @BeforeEach
    void setUp() {
        service = new MarcacaoService(
                marcacaoRepository, funcionarioRepository, apuracaoDiariaService, FIXED_CLOCK);
    }

    @Test
    void deveRegistrarMarcacaoEmitirComprovanteEAcionarApuracao() {
        Funcionario funcionario = criarFuncionario(true);
        LocalDate hoje = LocalDate.now(FIXED_CLOCK);

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(funcionario));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, hoje.atStartOfDay(), hoje.atTime(LocalTime.MAX)))
                .thenReturn(List.of());
        when(marcacaoRepository.save(any(Marcacao.class))).thenAnswer(inv -> {
            Marcacao m = inv.getArgument(0);
            m.setId(50L);
            return m;
        });

        MarcacaoRequest request = new MarcacaoRequest(
                FUNCIONARIO_ID, TipoMarcacao.ENTRADA, null, " WEB_ANGULAR ", false, null);
        MarcacaoComprovanteResponse response = service.registrar(request);

        assertEquals(50L, response.marcacao().id());
        assertEquals("WEB_ANGULAR", response.marcacao().dispositivo());
        assertTrue(response.comprovante().contains("COMPROVANTE DE PONTO"));
        assertTrue(response.comprovante().contains("Ana Souza"));
        verify(apuracaoDiariaService).apurarDia(FUNCIONARIO_ID, hoje);
    }

    @Test
    void deveImpedirRegistroParaFuncionarioInativoOuInexistente() {
        MarcacaoRequest request = new MarcacaoRequest(
                FUNCIONARIO_ID, TipoMarcacao.ENTRADA, null, "WEB", false, null);

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.registrar(request));

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(criarFuncionario(false)));
        assertThrows(BusinessRuleException.class, () -> service.registrar(request));
    }

    @Test
    void deveRejeitarMarcacaoOriginalInexistente() {
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(criarFuncionario(true)));
        when(marcacaoRepository.existsById(999L)).thenReturn(false);
        MarcacaoRequest request = new MarcacaoRequest(
                FUNCIONARIO_ID, TipoMarcacao.ENTRADA, null, "WEB", true, 999L);

        assertThrows(ResourceNotFoundException.class, () -> service.registrar(request));
    }

    @Test
    void deveImpedirRegistroDuplicadoDoMesmoTipoNoDia() {
        LocalDate hoje = LocalDate.now(FIXED_CLOCK);
        Marcacao existente = new Marcacao(
                10L, FUNCIONARIO_ID, TipoMarcacao.ENTRADA, LocalDateTime.now(FIXED_CLOCK), "WEB", false, null);

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(criarFuncionario(true)));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, hoje.atStartOfDay(), hoje.atTime(LocalTime.MAX)))
                .thenReturn(List.of(existente));

        MarcacaoRequest request = new MarcacaoRequest(
                FUNCIONARIO_ID, TipoMarcacao.ENTRADA, null, "WEB", false, null);

        assertThrows(BusinessRuleException.class, () -> service.registrar(request));
    }

    @Test
    void deveListarEBuscarMarcacaoPorId() {
        Marcacao m = new Marcacao(
                10L, FUNCIONARIO_ID, TipoMarcacao.ENTRADA, LocalDateTime.now(FIXED_CLOCK), "WEB", false, null);
        when(marcacaoRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(List.of(m));
        when(marcacaoRepository.findAll()).thenReturn(List.of(m));
        when(marcacaoRepository.findById(10L)).thenReturn(Optional.of(m));
        when(marcacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(1, service.listar(FUNCIONARIO_ID).size());
        assertEquals(1, service.listar(null).size());
        assertEquals(10L, service.buscarPorId(10L).id());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    private Funcionario criarFuncionario(boolean ativo) {
        Funcionario f = new Funcionario();
        f.setId(FUNCIONARIO_ID);
        f.setNome("Ana Souza");
        f.setMatricula("MAT-001");
        f.setAtivo(ativo);
        return f;
    }
}
