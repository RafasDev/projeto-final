package br.com.scp.application.service;

import br.com.scp.application.dto.DiaApuradoResponse;
import br.com.scp.application.dto.EspelhoPontoResponse;
import br.com.scp.application.dto.MarcacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class EspelhoPontoService {

    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final FeriadoRepository feriadoRepository;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final BancoHorasService bancoHorasService;

    public EspelhoPontoService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            MarcacaoRepository marcacaoRepository,
            FeriadoRepository feriadoRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            BancoHorasService bancoHorasService) {
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.feriadoRepository = feriadoRepository;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.bancoHorasService = bancoHorasService;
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

        Set<LocalDate> feriados = feriadoRepository.findByDataBetween(inicio, fim).stream()
                .map(Feriado::getData)
                .collect(Collectors.toSet());

        List<DiaApuradoResponse> dias = new ArrayList<>();
        long totalTrabalhado = 0;
        long totalPrevisto = 0;
        long totalAtrasos = 0;
        long totalHorasExtras = 0;
        int totalFaltasInjustificadas = 0;
        int totalFaltasJustificadas = 0;

        for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(1)) {
            boolean ehFeriado = feriados.contains(data);
            ApuracaoDiaria apuracao = apuracaoDiariaService.apurarDia(funcionarioId, data);
            long previstos = (!ehFeriado && jornada.ehDiaDeTrabalho(data.getDayOfWeek()))
                    ? jornada.getCargaHorariaDiariaMinutos()
                    : 0L;
            long trabalhados = apuracao.getHorasTrabalhadasMin();
            long saldoDia = apuracao.getHorasExtrasMin() - apuracao.getAtrasoMin();

            totalTrabalhado += trabalhados;
            totalPrevisto += previstos;
            totalAtrasos += apuracao.getAtrasoMin();
            totalHorasExtras += apuracao.getHorasExtrasMin();
            if (Boolean.TRUE.equals(apuracao.getFalta())) {
                if (Boolean.TRUE.equals(apuracao.getFaltaJustificada())) {
                    totalFaltasJustificadas++;
                } else {
                    totalFaltasInjustificadas++;
                }
            }

            List<MarcacaoResponse> marcacoesDia = marcacoesPorDia.getOrDefault(data, List.of()).stream()
                    .map(MarcacaoResponse::fromDomain)
                    .toList();

            dias.add(new DiaApuradoResponse(
                    data,
                    ehFeriado,
                    Boolean.TRUE.equals(apuracao.getFalta()),
                    Boolean.TRUE.equals(apuracao.getFaltaJustificada()),
                    trabalhados,
                    previstos,
                    apuracao.getAtrasoMin(),
                    apuracao.getHorasExtrasMin(),
                    saldoDia,
                    formatarDuracao(trabalhados, false),
                    marcacoesDia
            ));
        }

        int saldoBanco = bancoHorasService.obterOuCriar(funcionarioId).getSaldoMin();
        long saldoPeriodo = totalHorasExtras - totalAtrasos;

        return new EspelhoPontoResponse(
                funcionario.getId(),
                funcionario.getNome(),
                inicio,
                fim,
                totalTrabalhado,
                totalPrevisto,
                totalAtrasos,
                totalHorasExtras,
                totalFaltasInjustificadas,
                totalFaltasJustificadas,
                saldoBanco,
                saldoPeriodo,
                formatarDuracao(totalTrabalhado, false),
                formatarDuracao(saldoPeriodo, true),
                dias
        );
    }

    private String formatarDuracao(long minutos, boolean incluirSinal) {
        String sinal = incluirSinal ? (minutos >= 0 ? "+" : "-") : "";
        long abs = Math.abs(minutos);
        return "%s%02d:%02d".formatted(sinal, abs / 60, abs % 60);
    }
}
