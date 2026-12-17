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

        Funcionario gestor = new Funcionario();
        gestor.setMatricula("MAT-001");
        gestor.setNome("Carlos Eduardo Lima");
        gestor.setEmail("carlos.lima@scp.local");
        gestor.setCargo("Gerente de Engenharia");
        gestor.setPerfil(PerfilAcesso.GESTOR);
        gestor.setFormaCompensacao(FormaCompensacao.BANCO_DE_HORAS);
        gestor.setAtivo(true);
        gestor.setJornadaId(comercial.getId());
        gestor = funcionarioRepository.save(gestor);
        criarBancoEUsuario(gestor, "carlos.lima", SENHA_PADRAO);

        Funcionario funcionaria = new Funcionario();
        funcionaria.setMatricula("MAT-002");
        funcionaria.setNome("Ana Beatriz Souza");
        funcionaria.setEmail("ana.souza@scp.local");
        funcionaria.setCargo("Desenvolvedora Fullstack");
        funcionaria.setPerfil(PerfilAcesso.FUNCIONARIO);
        funcionaria.setFormaCompensacao(FormaCompensacao.BANCO_DE_HORAS);
        funcionaria.setAtivo(true);
        funcionaria.setJornadaId(comercial.getId());
        funcionaria.setGestorId(gestor.getId());
        funcionaria = funcionarioRepository.save(funcionaria);
        criarBancoEUsuario(funcionaria, "ana.souza", SENHA_PADRAO);

        Funcionario rh = new Funcionario();
        rh.setMatricula("MAT-003");
        rh.setNome("Mariana Costa");
        rh.setEmail("mariana.costa@scp.local");
        rh.setCargo("Analista de RH");
        rh.setPerfil(PerfilAcesso.RH);
        rh.setFormaCompensacao(FormaCompensacao.PAGAMENTO);
        rh.setAtivo(true);
        rh.setJornadaId(comercial.getId());
        rh = funcionarioRepository.save(rh);
        criarBancoEUsuario(rh, "mariana.costa", SENHA_PADRAO);
    }

    private void criarBancoEUsuario(Funcionario func, String login, String senhaPadrao) {
        bancoHorasRepository.save(new BancoHoras(func.getId(), 0));
        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hash(senhaPadrao, salt);
        Usuario usuario = new Usuario();
        usuario.setFuncionarioId(func.getId());
        usuario.setLogin(login);
        usuario.setSenhaHash(hash);
        usuario.setSalt(salt);
        usuario.setPerfil(func.getPerfil());
        usuario.setAtivo(Boolean.TRUE);
        usuarioRepository.save(usuario);
    }
}