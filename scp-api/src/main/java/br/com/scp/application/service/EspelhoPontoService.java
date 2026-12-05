package br.com.scp.application.service;

import br.com.scp.application.dto.DiaApuradoResponse;
import br.com.scp.application.dto.EspelhoPontoResponse;
import br.com.scp.application.dto.MarcacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class EspelhoPontoService {

    private static final long TOLERANCIA_DIARIA_MINUTOS = 10L;

    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final FeriadoRepository feriadoRepository;
    private final SolicitacaoRepository solicitacaoRepository;

    public EspelhoPontoService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            SolicitacaoRepository solicitacaoRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.feriadoRepository = feriadoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    public EspelhoPontoResponse gerarEspelho(Long funcionarioId, LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw new BusinessRuleException("Data inicial não pode ser posterior à data final.");
        }

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", funcionarioId));
        Jornada jornada = jornadaRepository.findById(funcionario.getJornadaId())
                .orElseThrow(() -> new ResourceNotFoundException("Jornada", funcionario.getJornadaId()));

        Map<LocalDate, List<Marcacao>> marcacoesPorDia = marcacaoRepository
                .findByFuncionarioIdAndDataHoraBetween(funcionarioId, inicio.atStartOfDay(), fim.atTime(LocalTime.MAX))
                .stream()
                .sorted(Comparator.comparing(Marcacao::getDataHora))
                .collect(Collectors.groupingBy(m -> m.getDataHora().toLocalDate()));

        Set<LocalDate> feriados = feriadoRepository.findByDataBetween(inicio, fim)
                .stream()
                .map(Feriado::getData)
                .collect(Collectors.toSet());

        Set<LocalDate> ausenciasJustificadas = solicitacaoRepository
                .findByFuncionarioIdAndDataReferenciaBetween(funcionarioId, inicio, fim)
                .stream()
                .filter(s -> s.getTipo() == TipoSolicitacao.AUSENCIA && s.getStatus() == StatusSolicitacao.APROVADA)
                .map(Solicitacao::getDataReferencia)
                .collect(Collectors.toSet());

        List<DiaApuradoResponse> dias = new ArrayList<>();
        long totalTrabalhado = 0;
        long totalPrevisto = 0;
        long totalSaldo = 0;

        for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(1)) {
            boolean ehFeriado = feriados.contains(data);
            boolean ehAusenciaJustificada = ausenciasJustificadas.contains(data);
            List<Marcacao> marcacoesDia = marcacoesPorDia.getOrDefault(data, List.of());

            long minutosTrabalhados = calcularMinutosTrabalhados(marcacoesDia);
            long minutosPrevistos = (!ehFeriado && !ehAusenciaJustificada && jornada.ehDiaDeTrabalho(data.getDayOfWeek()))
                    ? jornada.getCargaHorariaDiariaMinutos()
                    : 0L;

            long saldoDia = calcularSaldoComTolerancia(minutosTrabalhados, minutosPrevistos);

            totalTrabalhado += minutosTrabalhados;
            totalPrevisto += minutosPrevistos;
            totalSaldo += saldoDia;

            dias.add(new DiaApuradoResponse(
                    data,
                    ehFeriado,
                    ehAusenciaJustificada,
                    minutosTrabalhados,
                    minutosPrevistos,
                    saldoDia,
                    formatarDuracao(minutosTrabalhados, false),
                    marcacoesDia.stream().map(MarcacaoResponse::fromDomain).toList()
            ));
        }

        return new EspelhoPontoResponse(
                funcionario.getId(),
                funcionario.getNome(),
                inicio,
                fim,
                totalTrabalhado,
                totalPrevisto,
                totalSaldo,
                formatarDuracao(totalTrabalhado, false),
                formatarDuracao(totalSaldo, true),
                dias
        );
    }

    private long calcularMinutosTrabalhados(List<Marcacao> marcacoes) {
        long minutos = 0;
        LocalDateTime inicioBloco = null;

        for (Marcacao marcacao : marcacoes) {
            TipoMarcacao tipo = marcacao.getTipo();
            if (tipo == TipoMarcacao.ENTRADA || tipo == TipoMarcacao.FIM_INTERVALO) {
                inicioBloco = marcacao.getDataHora();
            } else if ((tipo == TipoMarcacao.INICIO_INTERVALO || tipo == TipoMarcacao.SAIDA) && inicioBloco != null) {
                minutos += Math.max(0, Duration.between(inicioBloco, marcacao.getDataHora()).toMinutes());
                inicioBloco = null;
            }
        }
        return minutos;
    }

    private long calcularSaldoComTolerancia(long trabalhados, long previstos) {
        long diferenca = trabalhados - previstos;
        if (previstos > 0 && Math.abs(diferenca) <= TOLERANCIA_DIARIA_MINUTOS) {
            return 0L;
        }
        return diferenca;
    }

    private String formatarDuracao(long minutos, boolean incluirSinal) {
        String sinal = "";
        if (incluirSinal) {
            sinal = minutos >= 0 ? "+" : "-";
        }
        long abs = Math.abs(minutos);
        return "%s%02d:%02d".formatted(sinal, abs / 60, abs % 60);
    }
}
