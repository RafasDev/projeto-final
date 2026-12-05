package br.com.scp.infrastructure.config;

import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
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

    public DataInitializer(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository,
            FeriadoRepository feriadoRepository) {
        this.jornadaRepository = jornadaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.feriadoRepository = feriadoRepository;
    }

    @Override
    public void run(String... args) {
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

        funcionarioRepository.save(new Funcionario(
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

        funcionarioRepository.save(new Funcionario(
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

        LocalDate natal = LocalDate.of(2026, 12, 25);
        if (!feriadoRepository.existsByData(natal)) {
            feriadoRepository.save(new Feriado(null, natal, "Natal"));
        }
    }
}
