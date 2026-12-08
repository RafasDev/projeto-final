package br.com.scp.infrastructure.config;

import br.com.scp.application.port.PasswordHasher;
import br.com.scp.application.port.TokenProvider;
import br.com.scp.application.service.ApuracaoDiariaService;
import br.com.scp.application.service.AuditoriaService;
import br.com.scp.application.service.AuthService;
import br.com.scp.application.service.AutorizacaoHoraExtraService;
import br.com.scp.application.service.BancoHorasService;
import br.com.scp.application.service.CompensacaoService;
import br.com.scp.application.service.EspelhoPontoService;
import br.com.scp.application.service.FechamentoPontoService;
import br.com.scp.application.service.FeriadoService;
import br.com.scp.application.service.FuncionarioService;
import br.com.scp.application.service.InconsistenciaService;
import br.com.scp.application.service.IndicadorEquipeService;
import br.com.scp.application.service.JornadaService;
import br.com.scp.application.service.MarcacaoService;
import br.com.scp.application.service.NotificacaoService;
import br.com.scp.application.service.ParametroConfiguracaoService;
import br.com.scp.application.service.SolicitacaoService;
import br.com.scp.application.service.UsuarioService;
import br.com.scp.domain.repository.AlteracaoPosFechamentoRepository;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.ArquivoFechamentoRepository;
import br.com.scp.domain.repository.AutorizacaoHoraExtraRepository;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.CompensacaoRepository;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.domain.repository.FechamentoPontoRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.InconsistenciaRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.NotificacaoRepository;
import br.com.scp.domain.repository.ParametroConfiguracaoRepository;
import br.com.scp.domain.repository.RegistroAuditoriaRepository;
import br.com.scp.domain.repository.ResumoMensalRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public AuditoriaService auditoriaService(
            RegistroAuditoriaRepository registroAuditoriaRepository, Clock clock) {
        return new AuditoriaService(registroAuditoriaRepository, clock);
    }

    @Bean
    public NotificacaoService notificacaoService(
            NotificacaoRepository notificacaoRepository,
            UsuarioRepository usuarioRepository,
            Clock clock) {
        return new NotificacaoService(notificacaoRepository, usuarioRepository, clock);
    }

    @Bean
    public ParametroConfiguracaoService parametroConfiguracaoService(
            ParametroConfiguracaoRepository parametroRepository,
            AuditoriaService auditoriaService) {
        return new ParametroConfiguracaoService(parametroRepository, auditoriaService);
    }

    @Bean
    public AuthService authService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider,
            AuditoriaService auditoriaService,
            Clock clock) {
        return new AuthService(
                usuarioRepository, funcionarioRepository, passwordHasher, tokenProvider, auditoriaService, clock);
    }

    @Bean
    public UsuarioService usuarioService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher,
            AuditoriaService auditoriaService) {
        return new UsuarioService(usuarioRepository, funcionarioRepository, passwordHasher, auditoriaService);
    }

    @Bean
    public JornadaService jornadaService(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository,
            AuditoriaService auditoriaService) {
        return new JornadaService(jornadaRepository, funcionarioRepository, auditoriaService);
    }

    @Bean
    public FuncionarioService funcionarioService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            BancoHorasRepository bancoHorasRepository,
            UsuarioRepository usuarioRepository,
            AuditoriaService auditoriaService) {
        return new FuncionarioService(
                funcionarioRepository, jornadaRepository, bancoHorasRepository, usuarioRepository, auditoriaService);
    }

    @Bean
    public FeriadoService feriadoService(
            FeriadoRepository feriadoRepository, AuditoriaService auditoriaService) {
        return new FeriadoService(feriadoRepository, auditoriaService);
    }

    @Bean
    public BancoHorasService bancoHorasService(
            BancoHorasRepository bancoHorasRepository,
            LancamentoBancoHorasRepository lancamentoRepository,
            FuncionarioRepository funcionarioRepository,
            ParametroConfiguracaoService parametroService) {
        return new BancoHorasService(
                bancoHorasRepository, lancamentoRepository, funcionarioRepository, parametroService);
    }

    @Bean
    public ApuracaoDiariaService apuracaoDiariaService(
            ApuracaoDiariaRepository apuracaoRepository,
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            SolicitacaoRepository solicitacaoRepository,
            AutorizacaoHoraExtraRepository autorizacaoRepository,
            CompensacaoRepository compensacaoRepository,
            ParametroConfiguracaoService parametroService,
            BancoHorasService bancoHorasService) {
        return new ApuracaoDiariaService(
                apuracaoRepository,
                funcionarioRepository,
                jornadaRepository,
                marcacaoRepository,
                feriadoRepository,
                solicitacaoRepository,
                autorizacaoRepository,
                compensacaoRepository,
                parametroService,
                bancoHorasService);
    }

    @Bean
    public InconsistenciaService inconsistenciaService(
            InconsistenciaRepository inconsistenciaRepository,
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            FeriadoRepository feriadoRepository,
            ParametroConfiguracaoService parametroService,
            NotificacaoService notificacaoService,
            Clock clock) {
        return new InconsistenciaService(
                inconsistenciaRepository,
                marcacaoRepository,
                funcionarioRepository,
                jornadaRepository,
                feriadoRepository,
                parametroService,
                notificacaoService,
                clock);
    }

    @Bean
    public MarcacaoService marcacaoService(
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            InconsistenciaService inconsistenciaService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService,
            Clock clock) {
        return new MarcacaoService(
                marcacaoRepository,
                funcionarioRepository,
                inconsistenciaService,
                apuracaoDiariaService,
                auditoriaService,
                clock);
    }

    @Bean
    public SolicitacaoService solicitacaoService(
            SolicitacaoRepository solicitacaoRepository,
            DecisaoRepository decisaoRepository,
            FuncionarioRepository funcionarioRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            ParametroConfiguracaoService parametroService,
            InconsistenciaService inconsistenciaService,
            ApuracaoDiariaService apuracaoDiariaService,
            NotificacaoService notificacaoService,
            AuditoriaService auditoriaService,
            Clock clock) {
        return new SolicitacaoService(
                solicitacaoRepository,
                decisaoRepository,
                funcionarioRepository,
                marcacaoRepository,
                feriadoRepository,
                parametroService,
                inconsistenciaService,
                apuracaoDiariaService,
                notificacaoService,
                auditoriaService,
                clock);
    }

    @Bean
    public AutorizacaoHoraExtraService autorizacaoHoraExtraService(
            AutorizacaoHoraExtraRepository autorizacaoRepository,
            FuncionarioRepository funcionarioRepository,
            ParametroConfiguracaoService parametroService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService,
            Clock clock) {
        return new AutorizacaoHoraExtraService(
                autorizacaoRepository,
                funcionarioRepository,
                parametroService,
                apuracaoDiariaService,
                auditoriaService,
                clock);
    }

    @Bean
    public CompensacaoService compensacaoService(
            CompensacaoRepository compensacaoRepository,
            FuncionarioRepository funcionarioRepository,
            BancoHorasService bancoHorasService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService) {
        return new CompensacaoService(
                compensacaoRepository,
                funcionarioRepository,
                bancoHorasService,
                apuracaoDiariaService,
                auditoriaService);
    }

    @Bean
    public EspelhoPontoService espelhoPontoService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            BancoHorasService bancoHorasService) {
        return new EspelhoPontoService(
                funcionarioRepository,
                jornadaRepository,
                marcacaoRepository,
                feriadoRepository,
                apuracaoDiariaService,
                bancoHorasService);
    }

    @Bean
    public FechamentoPontoService fechamentoPontoService(
            FechamentoPontoRepository fechamentoRepository,
            ResumoMensalRepository resumoRepository,
            ArquivoFechamentoRepository arquivoRepository,
            AlteracaoPosFechamentoRepository alteracaoRepository,
            FuncionarioRepository funcionarioRepository,
            InconsistenciaRepository inconsistenciaRepository,
            SolicitacaoRepository solicitacaoRepository,
            ApuracaoDiariaRepository apuracaoRepository,
            FeriadoRepository feriadoRepository,
            ParametroConfiguracaoService parametroService,
            ApuracaoDiariaService apuracaoDiariaService,
            BancoHorasService bancoHorasService,
            AuditoriaService auditoriaService,
            Clock clock) {
        return new FechamentoPontoService(
                fechamentoRepository,
                resumoRepository,
                arquivoRepository,
                alteracaoRepository,
                funcionarioRepository,
                inconsistenciaRepository,
                solicitacaoRepository,
                apuracaoRepository,
                feriadoRepository,
                parametroService,
                apuracaoDiariaService,
                bancoHorasService,
                auditoriaService,
                clock);
    }

    @Bean
    public IndicadorEquipeService indicadorEquipeService(
            FuncionarioRepository funcionarioRepository,
            ApuracaoDiariaRepository apuracaoRepository) {
        return new IndicadorEquipeService(funcionarioRepository, apuracaoRepository);
    }
}
