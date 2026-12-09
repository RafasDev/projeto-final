package br.com.scp.infrastructure.config;

import br.com.scp.application.port.PasswordHasher;
import br.com.scp.application.service.ParametroConfiguracaoService;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.ParametroConfiguracao;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.ParametroConfiguracaoRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "scp.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final JornadaRepository jornadaRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final FeriadoRepository feriadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final BancoHorasRepository bancoHorasRepository;
    private final ParametroConfiguracaoRepository parametroRepository;
    private final PasswordHasher passwordHasher;

    public DataInitializer(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository,
            FeriadoRepository feriadoRepository,
            UsuarioRepository usuarioRepository,
            BancoHorasRepository bancoHorasRepository,
            ParametroConfiguracaoRepository parametroRepository,
            PasswordHasher passwordHasher) {
        this.jornadaRepository = jornadaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.feriadoRepository = feriadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.bancoHorasRepository = bancoHorasRepository;
        this.parametroRepository = parametroRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void run(String... args) {
        seedParametros();

        if (!jornadaRepository.findAll().isEmpty()) {
            return;
        }

        Jornada comercial = jornadaRepository.save(new Jornada(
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
                        DayOfWeek.FRIDAY
                )
        ));

        Funcionario gestor = funcionarioRepository.save(new Funcionario(
                null,
                "MAT-001",
                "Carlos Eduardo Lima",
                "carlos.lima@scp.local",
                "Gerente de Engenharia",
                PerfilAcesso.GESTOR,
                FormaCompensacao.BANCO_DE_HORAS,
                true,
                comercial.getId(),
                null
        ));
        criarBancoEUsuario(gestor, "carlos.lima", "123456");

        Funcionario funcionaria = funcionarioRepository.save(new Funcionario(
                null,
                "MAT-002",
                "Ana Beatriz Souza",
                "ana.souza@scp.local",
                "Desenvolvedora Fullstack",
                PerfilAcesso.FUNCIONARIO,
                FormaCompensacao.BANCO_DE_HORAS,
                true,
                comercial.getId(),
                gestor.getId()
        ));
        criarBancoEUsuario(funcionaria, "ana.souza", "123456");

        Funcionario rh = funcionarioRepository.save(new Funcionario(
                null,
                "MAT-003",
                "Mariana Costa",
                "mariana.costa@scp.local",
                "Analista de RH",
                PerfilAcesso.RH,
                FormaCompensacao.PAGAMENTO,
                true,
                comercial.getId(),
                null
        ));
        criarBancoEUsuario(rh, "mariana.costa", "123456");

        LocalDate natal = LocalDate.of(2026, 12, 25);
        if (!feriadoRepository.existsByData(natal)) {
            feriadoRepository.save(new Feriado(null, natal, "Natal"));
        }
    }

    private void criarBancoEUsuario(Funcionario func, String login, String senhaPadrao) {
        bancoHorasRepository.save(new BancoHoras(func.getId(), 0));
        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hash(senhaPadrao, salt);
        usuarioRepository.save(new Usuario(
                null, func.getId(), login, hash, salt, func.getPerfil(), Boolean.TRUE, null));
    }

    private void seedParametros() {
        List<ParametroConfiguracao> defaults = List.of(
                new ParametroConfiguracao(ParametroConfiguracaoService.TOLERANCIA_POR_MARCACAO_MIN, "5", "Tolerância em minutos por marcação (RN04)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.TOLERANCIA_DIARIA_MIN, "10", "Limite diário de tolerância em minutos (RN04)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.LIMITE_HORA_EXTRA_DIA_MIN, "120", "Limite máximo de hora extra por dia em minutos (RN07)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.PRAZO_DECISAO_GESTOR_DIAS_UTEIS, "2", "Prazo em dias úteis para decisão do gestor (RN12)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.PRAZO_SOLICITACAO_GESTOR_DIAS_UTEIS, "3", "Prazo em dias úteis após o qual ajustes vão direto ao RH (RN09)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.VALIDADE_BANCO_HORAS_MESES, "6", "Prazo de validade dos créditos do banco de horas em meses (RN08)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.ADICIONAL_HORA_EXTRA_PERCENTUAL, "50", "Percentual de adicional para horas extras de banco vencido"),
                new ParametroConfiguracao(ParametroConfiguracaoService.INTERVALO_MINIMO_MIN, "60", "Duração mínima do intervalo intrajornada em minutos (RN05)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.DESCANSO_INTERJORNADA_MIN, "660", "Descanso mínimo entre jornadas em minutos - 11h (RN06)"),
                new ParametroConfiguracao(ParametroConfiguracaoService.PRAZO_FECHAMENTO_DIA_UTIL, "3", "Dia útil limite do mês seguinte para fechamento (RN13)")
        );
        for (ParametroConfiguracao p : defaults) {
            if (!parametroRepository.existsByChave(p.getChave())) {
                parametroRepository.save(p);
            }
        }
    }
}
