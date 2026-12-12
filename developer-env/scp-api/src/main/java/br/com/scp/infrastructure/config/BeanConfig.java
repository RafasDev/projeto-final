package br.com.scp.infrastructure.config;

import br.com.scp.application.port.PasswordHasher;
import br.com.scp.application.port.TokenProvider;
import br.com.scp.application.service.ApuracaoDiariaService;
import br.com.scp.application.service.AuthService;
import br.com.scp.application.service.BancoHorasService;
import br.com.scp.application.service.EspelhoPontoService;
import br.com.scp.application.service.FuncionarioService;
import br.com.scp.application.service.JornadaService;
import br.com.scp.application.service.MarcacaoService;
import br.com.scp.application.service.SolicitacaoService;
import br.com.scp.application.service.UsuarioService;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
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
    public AuthService authService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider,
            Clock clock) {
        return new AuthService(
                usuarioRepository, funcionarioRepository, passwordHasher, tokenProvider, clock);
    }

    @Bean
    public UsuarioService usuarioService(
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordHasher passwordHasher) {
        return new UsuarioService(usuarioRepository, funcionarioRepository, passwordHasher);
    }

    @Bean
    public JornadaService jornadaService(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository) {
        return new JornadaService(jornadaRepository, funcionarioRepository);
    }

    @Bean
    public FuncionarioService funcionarioService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            BancoHorasRepository bancoHorasRepository,
            UsuarioRepository usuarioRepository) {
        return new FuncionarioService(
                funcionarioRepository, jornadaRepository, bancoHorasRepository, usuarioRepository);
    }

    @Bean
    public BancoHorasService bancoHorasService(
            BancoHorasRepository bancoHorasRepository,
            LancamentoBancoHorasRepository lancamentoRepository,
            FuncionarioRepository funcionarioRepository) {
        return new BancoHorasService(
                bancoHorasRepository, lancamentoRepository, funcionarioRepository);
    }

    @Bean
    public ApuracaoDiariaService apuracaoDiariaService(
            ApuracaoDiariaRepository apuracaoRepository,
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            SolicitacaoRepository solicitacaoRepository,
            BancoHorasService bancoHorasService) {
        return new ApuracaoDiariaService(
                apuracaoRepository,
                funcionarioRepository,
                jornadaRepository,
                marcacaoRepository,
                solicitacaoRepository,
                bancoHorasService);
    }

    @Bean
    public MarcacaoService marcacaoService(
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            Clock clock) {
        return new MarcacaoService(
                marcacaoRepository,
                funcionarioRepository,
                apuracaoDiariaService,
                clock);
    }

    @Bean
    public SolicitacaoService solicitacaoService(
            SolicitacaoRepository solicitacaoRepository,
            DecisaoRepository decisaoRepository,
            FuncionarioRepository funcionarioRepository,
            MarcacaoRepository marcacaoRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            Clock clock) {
        return new SolicitacaoService(
                solicitacaoRepository,
                decisaoRepository,
                funcionarioRepository,
                marcacaoRepository,
                apuracaoDiariaService,
                clock);
    }

    @Bean
    public EspelhoPontoService espelhoPontoService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            BancoHorasService bancoHorasService) {
        return new EspelhoPontoService(
                funcionarioRepository,
                jornadaRepository,
                marcacaoRepository,
                apuracaoDiariaService,
                bancoHorasService);
    }
}