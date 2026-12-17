package br.com.scp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import br.com.scp.application.service.ApuracaoDiariaService;
import br.com.scp.application.service.BancoHorasService;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApuracaoDiariaRulesTest {

        @Autowired
        private JornadaRepository jornadaRepository;
        @Autowired
        private FuncionarioRepository funcionarioRepository;
        @Autowired
        private MarcacaoRepository marcacaoRepository;
        @Autowired
        private ApuracaoDiariaService apuracaoDiariaService;
        @Autowired
        private BancoHorasService bancoHorasService;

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
                Funcionario funcionario = new Funcionario();
                funcionario.setMatricula("MAT-100");
                funcionario.setNome("João Teste");
                funcionario.setEmail("joao@scp.local");
                funcionario.setCargo("Analista");
                funcionario.setPerfil(PerfilAcesso.FUNCIONARIO);
                funcionario.setFormaCompensacao(FormaCompensacao.BANCO_DE_HORAS);
                funcionario.setAtivo(true);
                funcionario.setJornadaId(j.getId());
                return funcionarioRepository.save(funcionario);
        }

        @Test
        void deveAplicarToleranciaDe5MinPorMarcacaoE10MinPorDia() {
                Funcionario f = criarFuncionarioComJornada();
                LocalDate dia = LocalDate.of(2026, 12, 7); // segunda-feira

                // Entrada +4min, saída -4min -> 472 min trabalhados (diferença -8min, cada
                // marcação <= 5min) -> atraso = 0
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
        void naoDeveGerarFaltaEmDiaDeFolga() {
                Funcionario f = criarFuncionarioComJornada();
                LocalDate sabado = LocalDate.of(2026, 12, 12); // sábado (fora da jornada seg-sex)

                ApuracaoDiaria apuracao = apuracaoDiariaService.apurarDia(f.getId(), sabado);
                assertFalse(apuracao.getFalta());
                assertEquals(0, apuracao.getAtrasoMin());
        }

        @Test
        void deveCreditarHorasExtrasNoBancoDeHorasQuandoExcederJornada() {
                Funcionario f = criarFuncionarioComJornada();
                LocalDate diaTrabalhoExtra = LocalDate.of(2026, 12, 8); // terça-feira

                // 08:00 às 19:00 com 1h de intervalo = 10h trabalhadas (2h / 120min extras)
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
                assertEquals(120, bancoHorasService.obterOuCriar(f.getId()).getSaldoMin());
        }
}