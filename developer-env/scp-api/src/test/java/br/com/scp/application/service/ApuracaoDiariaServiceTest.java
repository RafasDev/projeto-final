package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.Ausencia;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApuracaoDiariaServiceTest {

    private static final Long FUNCIONARIO_ID = 1L;
    private static final Long JORNADA_ID = 10L;

    @Mock
    private ApuracaoDiariaRepository apuracaoRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private JornadaRepository jornadaRepository;
    @Mock
    private MarcacaoRepository marcacaoRepository;
    @Mock
    private SolicitacaoRepository solicitacaoRepository;
    @Mock
    private BancoHorasService bancoHorasService;

    @InjectMocks
    private ApuracaoDiariaService service;

    @Test
    void deveAplicarToleranciaDe5MinPorMarcacaoE10MinPorDia() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        prepararContexto(FormaCompensacao.BANCO_DE_HORAS, dia, List.of(
                marcacao(dia, 8, 4, TipoMarcacao.ENTRADA),
                marcacao(dia, 12, 0, TipoMarcacao.INICIO_INTERVALO),
                marcacao(dia, 13, 0, TipoMarcacao.FIM_INTERVALO),
                marcacao(dia, 16, 56, TipoMarcacao.SAIDA)), List.of());

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, dia);

        assertEquals(472, apuracao.getHorasTrabalhadasMin());
        assertEquals(0, apuracao.getAtrasoMin());
        assertEquals(0, apuracao.getHorasExtrasMin());
        assertFalse(apuracao.getFalta());
        verify(bancoHorasService).sincronizarCreditoDiario(FUNCIONARIO_ID, dia, 0);
    }

    @Test
    void deveApurarAtrasoQuandoUltrapassarToleranciaPorMarcacao() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        prepararContexto(FormaCompensacao.BANCO_DE_HORAS, dia, List.of(
                marcacao(dia, 8, 6, TipoMarcacao.ENTRADA),
                marcacao(dia, 12, 0, TipoMarcacao.INICIO_INTERVALO),
                marcacao(dia, 13, 0, TipoMarcacao.FIM_INTERVALO),
                marcacao(dia, 17, 0, TipoMarcacao.SAIDA)), List.of());

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, dia);

        assertEquals(474, apuracao.getHorasTrabalhadasMin());
        assertEquals(6, apuracao.getAtrasoMin());
        assertEquals(0, apuracao.getHorasExtrasMin());
        assertFalse(apuracao.getFalta());
    }

    @Test
    void naoDeveGerarFaltaEmDiaDeFolga() {
        LocalDate sabado = LocalDate.of(2026, 12, 12);
        prepararContexto(FormaCompensacao.BANCO_DE_HORAS, sabado, List.of(), List.of());

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, sabado);

        assertFalse(apuracao.getFalta());
        assertFalse(apuracao.getFaltaJustificada());
        assertEquals(0, apuracao.getAtrasoMin());
        assertEquals(0, apuracao.getHorasExtrasMin());
    }

    @Test
    void deveRegistrarFaltaJustificadaQuandoHouverAusenciaAprovada() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        Ausencia ausencia = new Ausencia(
                5L, FUNCIONARIO_ID, LocalDateTime.of(dia, LocalTime.of(9, 0)),
                "Consulta", StatusSolicitacao.APROVADA, dia, List.of());
        prepararContexto(FormaCompensacao.PAGAMENTO, dia, List.of(), List.of(ausencia));

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, dia);

        assertTrue(apuracao.getFalta());
        assertTrue(apuracao.getFaltaJustificada());
        verify(bancoHorasService, never()).sincronizarCreditoDiario(any(), any(), eq(0));
    }

    @Test
    void deveRegistrarFaltaInjustificadaQuandoNaoHouverAusenciaAprovada() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        prepararContexto(FormaCompensacao.PAGAMENTO, dia, List.of(), List.of());

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, dia);

        assertTrue(apuracao.getFalta());
        assertFalse(apuracao.getFaltaJustificada());
    }

    @Test
    void deveCreditarHorasExtrasLimitadasA120MinNoBancoDeHoras() {
        LocalDate dia = LocalDate.of(2026, 12, 8);
        prepararContexto(FormaCompensacao.BANCO_DE_HORAS, dia, List.of(
                marcacao(dia, 8, 0, TipoMarcacao.ENTRADA),
                marcacao(dia, 12, 0, TipoMarcacao.INICIO_INTERVALO),
                marcacao(dia, 13, 0, TipoMarcacao.FIM_INTERVALO),
                marcacao(dia, 19, 30, TipoMarcacao.SAIDA)), List.of());

        ApuracaoDiaria existente = new ApuracaoDiaria();
        existente.setId(99L);
        when(apuracaoRepository.findByFuncionarioIdAndData(FUNCIONARIO_ID, dia))
                .thenReturn(Optional.of(existente));

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, dia);

        assertEquals(99L, apuracao.getId());
        assertEquals(120, apuracao.getHorasExtrasMin());
        verify(bancoHorasService).sincronizarCreditoDiario(FUNCIONARIO_ID, dia, 120);
    }

    @Test
    void deveCalcularHorasExtrasEmDiaDeFolgaSemAcionarBancoQuandoPagamento() {
        LocalDate sabado = LocalDate.of(2026, 12, 12);
        prepararContexto(FormaCompensacao.PAGAMENTO, sabado, List.of(
                marcacao(sabado, 9, 0, TipoMarcacao.ENTRADA),
                marcacao(sabado, 11, 0, TipoMarcacao.SAIDA)), List.of());

        ApuracaoDiaria apuracao = service.apurarDia(FUNCIONARIO_ID, sabado);

        assertEquals(120, apuracao.getHorasExtrasMin());
        assertFalse(apuracao.getFalta());
        verify(bancoHorasService, never()).sincronizarCreditoDiario(any(), any(), any(Integer.class));
    }

    @Test
    void deveLancarExcecaoQuandoFuncionarioOuJornadaNaoExistir() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.apurarDia(FUNCIONARIO_ID, dia));

        Funcionario func = criarFuncionario(FormaCompensacao.BANCO_DE_HORAS);
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(func));
        when(jornadaRepository.findById(JORNADA_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.apurarDia(FUNCIONARIO_ID, dia));
    }

    private void prepararContexto(
            FormaCompensacao forma, LocalDate dia, List<Marcacao> marcacoes, List<Ausencia> ausencias) {
        Funcionario funcionario = criarFuncionario(forma);
        Jornada jornada = new Jornada(
                JORNADA_ID, "Comercial 8h", 480, LocalTime.of(8, 0), LocalTime.of(17, 0), 60,
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY));

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(funcionario));
        when(jornadaRepository.findById(JORNADA_ID)).thenReturn(Optional.of(jornada));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, dia.atStartOfDay(), dia.atTime(LocalTime.MAX)))
                .thenReturn(marcacoes);
        when(solicitacaoRepository.findByFuncionarioIdAndDataReferenciaBetween(FUNCIONARIO_ID, dia, dia))
                .thenReturn(List.copyOf(ausencias));
        when(apuracaoRepository.findByFuncionarioIdAndData(FUNCIONARIO_ID, dia)).thenReturn(Optional.empty());
        when(apuracaoRepository.save(any(ApuracaoDiaria.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Funcionario criarFuncionario(FormaCompensacao forma) {
        Funcionario f = new Funcionario();
        f.setId(FUNCIONARIO_ID);
        f.setMatricula("MAT-001");
        f.setNome("Ana Souza");
        f.setEmail("ana@scp.local");
        f.setCargo("Dev");
        f.setPerfil(PerfilAcesso.FUNCIONARIO);
        f.setFormaCompensacao(forma);
        f.setAtivo(true);
        f.setJornadaId(JORNADA_ID);
        return f;
    }

    private Marcacao marcacao(LocalDate dia, int hora, int minuto, TipoMarcacao tipo) {
        return new Marcacao(
                null, FUNCIONARIO_ID, tipo, LocalDateTime.of(dia, LocalTime.of(hora, minuto)),
                "WEB", false, null);
    }
}
