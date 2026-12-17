package br.com.scp.application.service;

import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ApuracaoDiariaService {

    private static final int TOLERANCIA_POR_MARCACAO_MIN = 5;
    private static final int TOLERANCIA_DIARIA_MIN = 10;
    private static final int LIMITE_HORA_EXTRA_DIA_MIN = 120;

    private final ApuracaoDiariaRepository apuracaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final BancoHorasService bancoHorasService;

    public ApuracaoDiariaService(
            ApuracaoDiariaRepository apuracaoRepository,
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            SolicitacaoRepository solicitacaoRepository,
            BancoHorasService bancoHorasService) {
        this.apuracaoRepository = apuracaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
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

        boolean diaDeTrabalho = jornada.ehDiaDeTrabalho(data.getDayOfWeek());
        int previstos = diaDeTrabalho ? jornada.getCargaHorariaDiariaMinutos() : 0;
        int trabalhados = calcularMinutosTrabalhados(marcacoes);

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
                falta = true;
                faltaJustificada = ausenciaAprovada;
            } else {
                int diferenca = calcularDiferencaComTolerancia(trabalhados, previstos, marcacoes, jornada);
                if (diferenca < 0) {
                    atrasoMin = Math.abs(diferenca);
                } else if (diferenca > 0) {
                    horasExtrasMin = Math.min(diferenca, LIMITE_HORA_EXTRA_DIA_MIN);
                }
            }
        } else if (trabalhados > 0) {
            horasExtrasMin = Math.min(trabalhados, LIMITE_HORA_EXTRA_DIA_MIN);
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

    private int calcularDiferencaComTolerancia(
            int trabalhados, int previstos, List<Marcacao> marcacoes, Jornada jornada) {
        int diferenca = trabalhados - previstos;
        if (Math.abs(diferenca) > TOLERANCIA_DIARIA_MIN) {
            return diferenca;
        }

        for (Marcacao m : marcacoes) {
            LocalTime hora = m.getDataHora().toLocalTime();
            if (m.getTipo() == TipoMarcacao.ENTRADA) {
                long desvio = Math.abs(Duration.between(jornada.getHoraEntrada(), hora).toMinutes());
                if (desvio > TOLERANCIA_POR_MARCACAO_MIN) {
                    return diferenca;
                }
            } else if (m.getTipo() == TipoMarcacao.SAIDA) {
                long desvio = Math.abs(Duration.between(jornada.getHoraSaida(), hora).toMinutes());
                if (desvio > TOLERANCIA_POR_MARCACAO_MIN) {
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
                ZoneId zona = ZoneId.systemDefault();
                ZonedDateTime inicioZoned = inicioBloco.atZone(zona);
                ZonedDateTime fimZoned = m.getDataHora().atZone(zona);
                minutos += (int) Math.max(0, Duration.between(inicioZoned, fimZoned).toMinutes());
                inicioBloco = null;
            }
        }
        return minutos;
    }
}