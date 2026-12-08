package br.com.scp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.scp.application.service.ApuracaoDiariaService;
import br.com.scp.application.service.BancoHorasService;
import br.com.scp.application.service.CompensacaoService;
import br.com.scp.application.dto.CompensacaoRequest;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.AutorizacaoHoraExtra;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.repository.AutorizacaoHoraExtraRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApuracaoDiariaRulesTest {

    @Autowired private JornadaRepository jornadaRepository;
    @Autowired private FuncionarioRepository funcionarioRepository;
    @Autowired private FeriadoRepository feriadoRepository;
    @Autowired private MarcacaoRepository marcacaoRepository;
    @Autowired private AutorizacaoHoraExtraRepository autorizacaoRepository;
    @Autowired private ApuracaoDiariaService apuracaoDiariaService;
    @Autowired private BancoHorasService bancoHorasService;
    @Autowired private CompensacaoService compensacaoService;

    private Funcionario criarFuncionarioComJornada() {
        Jornada j = jornadaRepository.save(new Jornada(
                null,
                "Comercial 8h",
                480,
                LocalTime.of(8, 0),
                LocalTime.of(17, 0),
                60,
                Set.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY,
                        DayOfWeek.FRIDAY)));
        return funcionarioRepository.save(new Funcionario(
                null,
                "MAT-100",
                "João Teste",
                "joao@scp.local",
                "Analista",
                PerfilAcesso.FUNCIONARIO,
                FormaCompensacao.BANCO_DE_HORAS,
                true,
                j.getId(),
                null));
    }

    @Test
    void deveAplicarToleranciaDe5MinPorMarcacaoE10MinPorDia() {
        Funcionario f = criarFuncionarioComJornada();
        LocalDate dia = LocalDate.of(2026, 12, 7); // segunda-feira

        // Entrada +4min, saída -4min -> 472 min trabalhados (diferença -8min, cada marcação <= 5min) -> atraso = 0
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.ENTRADA,
                LocalDateTime.of(dia, LocalTime.of(8, 4)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.INICIO_INTERVALO,
                LocalDateTime.of(dia, LocalTime.of(12, 0)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.FIM_INTERVALO,
                LocalDateTime.of(dia, LocalTime.of(13, 0)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.SAIDA,
                LocalDateTime.of(dia, LocalTime.of(16, 56)), "WEB", false, null));

        ApuracaoDiaria apuracao = apuracaoDiariaService.apurarDia(f.getId(), dia);
        assertEquals(0, apuracao.getAtrasoMin());
        assertEquals(0, apuracao.getHorasExtrasMin());
        assertFalse(apuracao.getFalta());
    }

    @Test
    void naoDeveGerarFaltaEmFeriado() {
        Funcionario f = criarFuncionarioComJornada();
        LocalDate natal = LocalDate.of(2026, 12, 25); // sexta-feira
        feriadoRepository.save(new Feriado(null, natal, "Natal"));

        ApuracaoDiaria apuracao = apuracaoDiariaService.apurarDia(f.getId(), natal);
        assertFalse(apuracao.getFalta());
        assertEquals(0, apuracao.getAtrasoMin());
    }

    @Test
    void deveCreditarCompensarELiquidarCreditosVencidosApos6MesesComAdicionalDe50PorCento() {
        Funcionario f = criarFuncionarioComJornada();
        LocalDate diaTrabalhoExtra = LocalDate.of(2026, 1, 5); // segunda-feira

        autorizacaoRepository.save(new AutorizacaoHoraExtra(
                null, f.getId(), f.getId(), diaTrabalhoExtra, 120, LocalDateTime.now()));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.ENTRADA,
                LocalDateTime.of(diaTrabalhoExtra, LocalTime.of(8, 0)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.INICIO_INTERVALO,
                LocalDateTime.of(diaTrabalhoExtra, LocalTime.of(12, 0)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.FIM_INTERVALO,
                LocalDateTime.of(diaTrabalhoExtra, LocalTime.of(13, 0)), "WEB", false, null));
        marcacaoRepository.save(new Marcacao(null, f.getId(), TipoMarcacao.SAIDA,
                LocalDateTime.of(diaTrabalhoExtra, LocalTime.of(19, 0)), "WEB", false, null));

        ApuracaoDiaria apuracao = apuracaoDiariaService.apurarDia(f.getId(), diaTrabalhoExtra);
        assertEquals(120, apuracao.getHorasExtrasMin());
        assertEquals(120, bancoHorasService.consultar(f.getId()).saldoMin());

        // Compensa 60 minutos em março
        compensacaoService.registrar(new CompensacaoRequest(f.getId(), LocalDate.of(2026, 3, 10), 60), f.getId(), 1L);
        assertEquals(60, bancoHorasService.consultar(f.getId()).saldoMin());

        // Após 6 meses (julho), os 60 min restantes vencem e são pagos com 50% de adicional -> 90 min
        Map<Long, Integer> pagos = bancoHorasService.liquidarCreditosVencidos(LocalDate.of(2026, 7, 31));
        assertTrue(pagos.containsKey(f.getId()));
        assertEquals(90, pagos.get(f.getId()));
        assertEquals(0, bancoHorasService.consultar(f.getId()).saldoMin());
    }
}
