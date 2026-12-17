package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import br.com.scp.application.dto.EspelhoPontoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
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
class EspelhoPontoServiceTest {

    private static final Long FUNCIONARIO_ID = 1L;
    private static final Long JORNADA_ID = 2L;

    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private JornadaRepository jornadaRepository;
    @Mock
    private MarcacaoRepository marcacaoRepository;
    @Mock
    private ApuracaoDiariaService apuracaoDiariaService;
    @Mock
    private BancoHorasService bancoHorasService;

    @InjectMocks
    private EspelhoPontoService service;

    @Test
    void deveLancarExcecaoQuandoInicioPosteriorAFim() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);
        LocalDate fim = LocalDate.of(2026, 12, 9);

        assertThrows(BusinessRuleException.class, () -> service.gerarEspelho(FUNCIONARIO_ID, inicio, fim));
    }

    @Test
    void deveLancarNotFoundQuandoFuncionarioNaoExistir() {
        LocalDate dia = LocalDate.of(2026, 12, 7);
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.gerarEspelho(FUNCIONARIO_ID, dia, dia));
    }

    @Test
    void deveGerarEspelhoConsolidandoTotaisFaltasESaldo() {
        LocalDate dia1 = LocalDate.of(2026, 12, 7);
        LocalDate dia2 = LocalDate.of(2026, 12, 8);

        Funcionario funcionario = new Funcionario();
        funcionario.setId(FUNCIONARIO_ID);
        funcionario.setNome("Ana Souza");
        funcionario.setJornadaId(JORNADA_ID);

        Jornada jornada = new Jornada(
                JORNADA_ID, "Comercial 8h", 480, LocalTime.of(8, 0), LocalTime.of(17, 0), 60,
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY));

        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(funcionario));
        when(jornadaRepository.findById(JORNADA_ID)).thenReturn(Optional.of(jornada));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, dia1.atStartOfDay(), dia2.atTime(LocalTime.MAX)))
                .thenReturn(List.of(new Marcacao(
                        10L, FUNCIONARIO_ID, TipoMarcacao.ENTRADA,
                        LocalDateTime.of(dia1, LocalTime.of(8, 0)), "WEB", false, null)));

        ApuracaoDiaria apDia1 = criarApuracao(dia1, 540, 0, 60, false, false);
        ApuracaoDiaria apDia2 = criarApuracao(dia2, 0, 0, 0, true, true);
        when(apuracaoDiariaService.apurarDia(FUNCIONARIO_ID, dia1)).thenReturn(apDia1);
        when(apuracaoDiariaService.apurarDia(FUNCIONARIO_ID, dia2)).thenReturn(apDia2);
        when(bancoHorasService.obterOuCriar(FUNCIONARIO_ID)).thenReturn(new BancoHoras(FUNCIONARIO_ID, 60));

        EspelhoPontoResponse espelho = service.gerarEspelho(FUNCIONARIO_ID, dia1, dia2);

        assertEquals(FUNCIONARIO_ID, espelho.funcionarioId());
        assertEquals(2, espelho.dias().size());
        assertEquals(540, espelho.totalMinutosTrabalhados());
        assertEquals(960, espelho.totalMinutosPrevistos());
        assertEquals(60, espelho.totalHorasExtrasMinutos());
        assertEquals(0, espelho.totalFaltasInjustificadas());
        assertEquals(1, espelho.totalFaltasJustificadas());
        assertEquals(60, espelho.saldoBancoHorasMinutos());
        assertEquals("09:00", espelho.totalTrabalhadoFormatado());
        assertEquals("+01:00", espelho.saldoFormatado());
        assertEquals(1, espelho.dias().get(0).marcacoes().size());
    }

    private ApuracaoDiaria criarApuracao(
            LocalDate data, int trabalhados, int atraso, int extras, boolean falta, boolean justificada) {
        ApuracaoDiaria a = new ApuracaoDiaria();
        a.setFuncionarioId(FUNCIONARIO_ID);
        a.setData(data);
        a.setHorasTrabalhadasMin(trabalhados);
        a.setAtrasoMin(atraso);
        a.setHorasExtrasMin(extras);
        a.setFalta(falta);
        a.setFaltaJustificada(justificada);
        return a;
    }
}
