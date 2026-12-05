package br.com.scp.application.service;

import br.com.scp.application.dto.InconsistenciaResponse;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Inconsistencia;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.model.enums.TipoInconsistencia;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoNotificacao;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.InconsistenciaRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class InconsistenciaService {

    private final InconsistenciaRepository inconsistenciaRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final FeriadoRepository feriadoRepository;
    private final ParametroConfiguracaoService parametroService;
    private final NotificacaoService notificacaoService;
    private final Clock clock;

    public InconsistenciaService(
            InconsistenciaRepository inconsistenciaRepository,
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            FeriadoRepository feriadoRepository,
            ParametroConfiguracaoService parametroService,
            NotificacaoService notificacaoService,
            Clock clock) {
        this.inconsistenciaRepository = inconsistenciaRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.feriadoRepository = feriadoRepository;
        this.parametroService = parametroService;
        this.notificacaoService = notificacaoService;
        this.clock = clock;
    }

    public List<InconsistenciaResponse> detectar(Long funcionarioId, LocalDate data) {
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", funcionarioId));
        Jornada jornada = jornadaRepository.findById(funcionario.getJornadaId())
                .orElseThrow(() -> new ResourceNotFoundException("Jornada", funcionario.getJornadaId()));

        List<Marcacao> marcacoesDia = marcacaoRepository
                .findByFuncionarioIdAndDataHoraBetween(funcionarioId, data.atStartOfDay(), data.atTime(LocalTime.MAX))
                .stream()
                .sorted(Comparator.comparing(Marcacao::getDataHora))
                .toList();

        Set<TipoInconsistencia> detectadasAgora = EnumSet.noneOf(TipoInconsistencia.class);
        int intervaloMinimo = parametroService.obterInteiro(
                ParametroConfiguracaoService.INTERVALO_MINIMO_MIN, 60);
        int descansoMinimo = parametroService.obterInteiro(
                ParametroConfiguracaoService.DESCANSO_INTERJORNADA_MIN, 660);

        // Verifica duas entradas seguidas e intervalo insuficiente
        boolean emTrabalho = false;
        LocalDateTime inicioIntervalo = null;
        for (Marcacao m : marcacoesDia) {
            switch (m.getTipo()) {
                case ENTRADA -> {
                    if (emTrabalho) {
                        detectadasAgora.add(TipoInconsistencia.DUAS_ENTRADAS_SEGUIDAS);
                    }
                    emTrabalho = true;
                }
                case INICIO_INTERVALO -> {
                    if (!emTrabalho) {
                        detectadasAgora.add(TipoInconsistencia.DUAS_ENTRADAS_SEGUIDAS);
                    }
                    emTrabalho = false;
                    inicioIntervalo = m.getDataHora();
                }
                case FIM_INTERVALO -> {
                    if (emTrabalho) {
                        detectadasAgora.add(TipoInconsistencia.DUAS_ENTRADAS_SEGUIDAS);
                    }
                    if (inicioIntervalo != null) {
                        long duracaoIntervalo = Duration.between(inicioIntervalo, m.getDataHora()).toMinutes();
                        if (duracaoIntervalo < intervaloMinimo) {
                            detectadasAgora.add(TipoInconsistencia.INTERVALO_INSUFICIENTE);
                        }
                        inicioIntervalo = null;
                    }
                    emTrabalho = true;
                }
                case SAIDA -> {
                    emTrabalho = false;
                }
            }
        }

        // Verifica descanso interjornada (< 11h) com a última saída do dia anterior
        if (!marcacoesDia.isEmpty()) {
            Marcacao primeiraDoDia = marcacoesDia.get(0);
            if (primeiraDoDia.getTipo() == TipoMarcacao.ENTRADA) {
                LocalDate diaAnterior = data.minusDays(1);
                Optional<Marcacao> ultimaSaidaAnterior = marcacaoRepository
                        .findByFuncionarioIdAndDataHoraBetween(
                                funcionarioId, diaAnterior.atStartOfDay(), diaAnterior.atTime(LocalTime.MAX))
                        .stream()
                        .filter(m -> m.getTipo() == TipoMarcacao.SAIDA)
                        .max(Comparator.comparing(Marcacao::getDataHora));
                if (ultimaSaidaAnterior.isPresent()) {
                    long descanso = Duration.between(ultimaSaidaAnterior.get().getDataHora(), primeiraDoDia.getDataHora())
                            .toMinutes();
                    if (descanso < descansoMinimo) {
                        detectadasAgora.add(TipoInconsistencia.DESCANSO_INSUFICIENTE);
                    }
                }
            }
        }

        // Verifica dia sem saída (para datas anteriores a hoje ou dias encerrados com entrada aberta)
        LocalDate hoje = LocalDate.now(clock);
        if (data.isBefore(hoje) && !marcacoesDia.isEmpty() && emTrabalho) {
            detectadasAgora.add(TipoInconsistencia.DIA_SEM_SAIDA);
        } else if (data.isBefore(hoje)
                && marcacoesDia.isEmpty()
                && jornada.ehDiaDeTrabalho(data.getDayOfWeek())
                && !feriadoRepository.findByDataBetween(data, data).stream().map(Feriado::getData).toList().contains(data)) {
            // Dia útil sem nenhuma marcação não é DIA_SEM_SAIDA (é falta), então não marca DIA_SEM_SAIDA aqui.
        }

        // Atualiza inconsistências existentes e registra novas
        List<Inconsistencia> existentes = inconsistenciaRepository.findByFuncionarioIdAndData(funcionarioId, data);
        for (Inconsistencia inc : existentes) {
            if (inc.getStatus() == StatusInconsistencia.ABERTA && !detectadasAgora.contains(inc.getTipo())) {
                inc.resolver();
                inconsistenciaRepository.save(inc);
            }
        }

        for (TipoInconsistencia tipo : detectadasAgora) {
            boolean jaAberta = existentes.stream()
                    .anyMatch(i -> i.getTipo() == tipo && i.getStatus() == StatusInconsistencia.ABERTA);
            if (!jaAberta) {
                Inconsistencia nova = new Inconsistencia(
                        null,
                        funcionarioId,
                        tipo,
                        data,
                        descrever(tipo, data),
                        StatusInconsistencia.ABERTA,
                        LocalDateTime.now(clock)
                );
                inconsistenciaRepository.save(nova);
                notificacaoService.notificar(
                        funcionarioId,
                        TipoNotificacao.INCONSISTENCIA,
                        "Inconsistência detectada em " + data + ": " + nova.getDescricao()
                );
            }
        }

        return inconsistenciaRepository.findByFuncionarioIdAndData(funcionarioId, data).stream()
                .filter(i -> i.getStatus() == StatusInconsistencia.ABERTA)
                .map(InconsistenciaResponse::fromDomain)
                .toList();
    }

    public List<InconsistenciaResponse> listar(Long funcionarioId, StatusInconsistencia status) {
        List<Inconsistencia> lista;
        if (funcionarioId != null) {
            lista = inconsistenciaRepository.findByFuncionarioId(funcionarioId).stream()
                    .filter(i -> status == null || i.getStatus() == status)
                    .toList();
        } else if (status != null) {
            lista = inconsistenciaRepository.findByStatus(status);
        } else {
            lista = inconsistenciaRepository.findByStatus(StatusInconsistencia.ABERTA);
        }
        return lista.stream().map(InconsistenciaResponse::fromDomain).toList();
    }

    public InconsistenciaResponse resolver(Long id) {
        Inconsistencia inc = inconsistenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inconsistência", id));
        inc.resolver();
        return InconsistenciaResponse.fromDomain(inconsistenciaRepository.save(inc));
    }

    private String descrever(TipoInconsistencia tipo, LocalDate data) {
        return switch (tipo) {
            case DUAS_ENTRADAS_SEGUIDAS -> "Duas marcações de entrada/retorno seguidas em " + data + ".";
            case DIA_SEM_SAIDA -> "Dia " + data + " possui entrada sem marcação de saída correspondente.";
            case INTERVALO_INSUFICIENTE -> "Intervalo intrajornada inferior ao mínimo configurado em " + data + ".";
            case DESCANSO_INSUFICIENTE -> "Descanso interjornada inferior a 11 horas antes da entrada em " + data + ".";
        };
    }
}
