package br.com.scp.infrastructure.config;

import br.com.scp.application.port.PasswordHasher;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.time.DayOfWeek;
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
    private final UsuarioRepository usuarioRepository;
    private final BancoHorasRepository bancoHorasRepository;
    private final PasswordHasher passwordHasher;

    public DataInitializer(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository,
            UsuarioRepository usuarioRepository,
            BancoHorasRepository bancoHorasRepository,
            PasswordHasher passwordHasher) {
        this.jornadaRepository = jornadaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.bancoHorasRepository = bancoHorasRepository;
        this.passwordHasher = passwordHasher;
    }
    private static final String SENHA_PADRAO = "123456";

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
                        DayOfWeek.FRIDAY)));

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
                null));
        criarBancoEUsuario(gestor, "carlos.lima", SENHA_PADRAO);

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
                gestor.getId()));
        criarBancoEUsuario(funcionaria, "ana.souza", SENHA_PADRAO);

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
                null));
        criarBancoEUsuario(rh, "mariana.costa", SENHA_PADRAO);
    }

    private void criarBancoEUsuario(Funcionario func, String login, String senhaPadrao) {
        bancoHorasRepository.save(new BancoHoras(func.getId(), 0));
        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hash(senhaPadrao, salt);
        usuarioRepository.save(new Usuario(
                null, func.getId(), login, hash, salt, func.getPerfil(), Boolean.TRUE, null));
    }
}