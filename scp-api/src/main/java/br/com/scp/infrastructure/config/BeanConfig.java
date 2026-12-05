package br.com.scp.infrastructure.config;

import br.com.scp.application.service.EspelhoPontoService;
import br.com.scp.application.service.FeriadoService;
import br.com.scp.application.service.FuncionarioService;
import br.com.scp.application.service.JornadaService;
import br.com.scp.application.service.MarcacaoService;
import br.com.scp.application.service.SolicitacaoService;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public JornadaService jornadaService(
            JornadaRepository jornadaRepository, FuncionarioRepository funcionarioRepository) {
        return new JornadaService(jornadaRepository, funcionarioRepository);
    }

    @Bean
    public FuncionarioService funcionarioService(
            FuncionarioRepository funcionarioRepository, JornadaRepository jornadaRepository) {
        return new FuncionarioService(funcionarioRepository, jornadaRepository);
    }

    @Bean
    public FeriadoService feriadoService(FeriadoRepository feriadoRepository) {
        return new FeriadoService(feriadoRepository);
    }

    @Bean
    public MarcacaoService marcacaoService(
            MarcacaoRepository marcacaoRepository, FuncionarioRepository funcionarioRepository) {
        return new MarcacaoService(marcacaoRepository, funcionarioRepository);
    }

    @Bean
    public SolicitacaoService solicitacaoService(
            SolicitacaoRepository solicitacaoRepository,
            FuncionarioRepository funcionarioRepository,
            MarcacaoRepository marcacaoRepository) {
        return new SolicitacaoService(solicitacaoRepository, funcionarioRepository, marcacaoRepository);
    }

    @Bean
    public EspelhoPontoService espelhoPontoService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            SolicitacaoRepository solicitacaoRepository) {
        return new EspelhoPontoService(
                funcionarioRepository,
                jornadaRepository,
                marcacaoRepository,
                feriadoRepository,
                solicitacaoRepository);
    }
}
