package br.com.scp.application.service;

import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.AutorizacaoHoraExtra;
import br.com.scp.domain.model.Compensacao;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.AutorizacaoHoraExtraRepository;
import br.com.scp.domain.repository.CompensacaoRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import br.com.scp.domain.exception.ResourceNotFoundException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ApuracaoDiariaService {

    private final ApuracaoDiariaRepository apuracaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final FeriadoRepository feriadoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final AutorizacaoHoraExtraRepository autorizacaoRepository;
    private final CompensacaoRepository compensacaoRepository;
    private final ParametroConfiguracaoService parametroService;
    private final BancoHorasService bancoHorasService;

    public ApuracaoDiariaService(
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
        this.apuracaoRepository = apuracaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.feriadoRepository = feriadoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.autorizacaoRepository = autorizacaoRepository;
        this.compensacaoRepository = compensacaoRepository;
        this.parametroService = parametroService;
        this.bancoHorasService = bancoHorasService;
    }

    public ApuracaoDiaria apurarDia(Long funcionarioId, LocalDate data) {
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", funcionarioId));
        Jornada jornada = jornadaRepository.findById(funcionario.getJornadaId())
                .orElseThrow(() -> new ResourceNotFoundException("Jornada", funcionario.getJornadaId()));

        List<Marcacao> marcacoes = marcacaoRepository
                .findByFuncionarioIdAndDataHoraBetween(funcionarioId, data.atStartOfDay(), data.atTime(LocalTime.MAX))
                .stream()
                .sorted(Comparator.comparing(Marcacao::getDataHora))
                .toList();

        boolean ehFeriado = !feriadoRepository.findByDataBetween(data, data).isEmpty();
        boolean diaDeTrabalho = jornada.ehDiaDeTrabalho(data.getDayOfWeek());
        int previstos = (!ehFeriado && diaDeTrabalho) ? jornada.getCargaHorariaDiariaMinutos() : 0;
        int trabalhados = calcularMinutosTrabalhados(marcacoes);

        int compensados = compensacaoRepository.findByFuncionarioIdAndDataBetween(funcionarioId, data, data)
                .stream()
                .mapToInt(Compensacao::getHorasMin)
                .sum();

        boolean ausenciaAprovada = solicitacaoRepository
                .findByFuncionarioIdAndDataReferenciaBetween(funcionarioId, data, data)
                .stream()
                .anyMatch(s -> s.getTipo() == TipoSolicitacao.AUSENCIA && s.getStatus() == StatusSolicitacao.APROVADA);

        int atrasoMin = 0;
        int horasExtrasMin = 0;
        boolean falta = false;
        boolean faltaJustificada = false;

        if (previstos > 0) {
            if (trabalhados == 0) {
                if (compensados >= previstos) {
                    // Compensação cobre o dia sem gerar falta nem desconto (RF33)
                    falta = false;
                } else {
                    falta = true;
                    faltaJustificada = ausenciaAprovada;
                }
            } else {
                int diferenca = calcularDiferencaComTolerancia(trabalhados, previstos, marcacoes, jornada);
                if (diferenca < 0) {
                    atrasoMin = Math.max(0, Math.abs(diferenca) - compensados);
                } else if (diferenca > 0) {
                    horasExtrasMin = apurarHoraExtraAutorizada(funcionarioId, data, diferenca);
                }
            }
        } else if (trabalhados > 0) {
            // Trabalho em feriado ou dia de folga: conta como hora extra apenas se autorizado (RN07)
            horasExtrasMin = apurarHoraExtraAutorizada(funcionarioId, data, trabalhados);
        }

        if (funcionario.getFormaCompensacao() == FormaCompensacao.BANCO_DE_HORAS) {
            bancoHorasService.sincronizarCreditoDiario(funcionarioId, data, horasExtrasMin);
        }

        Optional<ApuracaoDiaria> existente = apuracaoRepository.findByFuncionarioIdAndData(funcionarioId, data);
        ApuracaoDiaria apuracao = existente.orElseGet(ApuracaoDiaria::new);
        apuracao.setFuncionarioId(funcionarioId);
        apuracao.setData(data);
        apuracao.setHorasTrabalhadasMin(trabalhados);
        apuracao.setAtrasoMin(atrasoMin);
        apuracao.setHorasExtrasMin(horasExtrasMin);
        apuracao.setFalta(falta);
        apuracao.setFaltaJustificada(faltaJustificada);
        return apuracaoRepository.save(apuracao);
    }

    private int apurarHoraExtraAutorizada(Long funcionarioId, LocalDate data, int excedenteMin) {
        int limiteDiario = parametroService.obterInteiro(
                ParametroConfiguracaoService.LIMITE_HORA_EXTRA_DIA_MIN, 120);
        return autorizacaoRepository.findByFuncionarioIdAndData(funcionarioId, data)
                .map(auth -> Math.min(excedenteMin, Math.min(auth.getHorasAutorizadasMin(), limiteDiario)))
                .orElse(0);
    }

    /**
     * RN04: tolerância de 5 minutos por marcação, limitada a 10 minutos por dia.
     */
    private int calcularDiferencaComTolerancia(
            int trabalhados, int previstos, List<Marcacao> marcacoes, Jornada jornada) {
        int toleranciaMarcacao = parametroService.obterInteiro(
                ParametroConfiguracaoService.TOLERANCIA_POR_MARCACAO_MIN, 5);
        int toleranciaDiaria = parametroService.obterInteiro(
                ParametroConfiguracaoService.TOLERANCIA_DIARIA_MIN, 10);

        int diferenca = trabalhados - previstos;
        if (Math.abs(diferenca) > toleranciaDiaria) {
            return diferenca;
        }

        // Verifica se entrada ou saída isolada ultrapassou a tolerância por marcação
        for (Marcacao m : marcacoes) {
            LocalTime hora = m.getDataHora().toLocalTime();
            if (m.getTipo() == TipoMarcacao.ENTRADA) {
                long desvio = Math.abs(Duration.between(jornada.getHoraEntrada(), hora).toMinutes());
                if (desvio > toleranciaMarcacao) {
                    return diferenca;
                }
            } else if (m.getTipo() == TipoMarcacao.SAIDA) {
                long desvio = Math.abs(Duration.between(jornada.getHoraSaida(), hora).toMinutes());
                if (desvio > toleranciaMarcacao) {
                    return diferenca;
                }
            }
        }
        return 0;
    }

    private int calcularMinutosTrabalhados(List<Marcacao> marcacoes) {
        int minutos = 0;
        LocalDateTime inicioBloco = null;
        for (Marcacao m : marcacoes) {
            TipoMarcacao tipo = m.getTipo();
            if (tipo == TipoMarcacao.ENTRADA || tipo == TipoMarcacao.FIM_INTERVALO) {
                inicioBloco = m.getDataHora();
            } else if ((tipo == TipoMarcacao.INICIO_INTERVALO || tipo == TipoMarcacao.SAIDA) && inicioBloco != null) {
                minutos += (int) Math.max(0, Duration.between(inicioBloco, m.getDataHora()).toMinutes());
                inicioBloco = null;
            }
        }
        return minutos;
    }
}
