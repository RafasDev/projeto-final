package br.com.scp.application.service;

import br.com.scp.application.dto.ArquivoFechamentoResponse;
import br.com.scp.application.dto.FechamentoPontoResponse;
import br.com.scp.application.dto.InconsistenciaResponse;
import br.com.scp.application.dto.PendenciasFechamentoResponse;
import br.com.scp.application.dto.ResumoMensalResponse;
import br.com.scp.application.dto.SolicitacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.AlteracaoPosFechamento;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.ArquivoFechamento;
import br.com.scp.domain.model.FechamentoPonto;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.ResumoMensal;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.StatusFechamento;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.repository.AlteracaoPosFechamentoRepository;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.ArquivoFechamentoRepository;
import br.com.scp.domain.repository.FechamentoPontoRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.InconsistenciaRepository;
import br.com.scp.domain.repository.ResumoMensalRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FechamentoPontoService {

    private final FechamentoPontoRepository fechamentoRepository;
    private final ResumoMensalRepository resumoRepository;
    private final ArquivoFechamentoRepository arquivoRepository;
    private final AlteracaoPosFechamentoRepository alteracaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final InconsistenciaRepository inconsistenciaRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final ApuracaoDiariaRepository apuracaoRepository;
    private final FeriadoRepository feriadoRepository;
    private final ParametroConfiguracaoService parametroService;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final BancoHorasService bancoHorasService;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public FechamentoPontoService(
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
        this.fechamentoRepository = fechamentoRepository;
        this.resumoRepository = resumoRepository;
        this.arquivoRepository = arquivoRepository;
        this.alteracaoRepository = alteracaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.inconsistenciaRepository = inconsistenciaRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.apuracaoRepository = apuracaoRepository;
        this.feriadoRepository = feriadoRepository;
        this.parametroService = parametroService;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.bancoHorasService = bancoHorasService;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    public PendenciasFechamentoResponse consultarPendencias(String periodo) {
        YearMonth ym = parsePeriodo(periodo);
        LocalDate inicio = ym.atDay(1);
        LocalDate fim = ym.atEndOfMonth();

        List<InconsistenciaResponse> inconsistencias = inconsistenciaRepository
                .findByStatusAndDataBetween(StatusInconsistencia.ABERTA, inicio, fim)
                .stream()
                .map(InconsistenciaResponse::fromDomain)
                .toList();

        List<SolicitacaoResponse> solicitacoes = solicitacaoRepository.findPendentesNoPeriodo(inicio, fim)
                .stream()
                .map(SolicitacaoResponse::fromDomain)
                .toList();

        boolean apto = inconsistencias.isEmpty() && solicitacoes.isEmpty();
        return new PendenciasFechamentoResponse(periodo, apto, inconsistencias, solicitacoes);
    }

    public FechamentoPontoResponse fechar(String periodo, Long rhFuncionarioId, Long usuarioLogadoId) {
        YearMonth ym = parsePeriodo(periodo);
        PendenciasFechamentoResponse pendencias = consultarPendencias(periodo);
        if (!pendencias.aptoParaFechamento()) {
            throw new BusinessRuleException(
                    "Existem inconsistências abertas ou solicitações pendentes no período " + periodo + " (RF36).");
        }

        FechamentoPonto fechamento = fechamentoRepository.findByPeriodo(periodo)
                .orElseGet(() -> criarAberto(periodo));
        if (fechamento.getStatus() == StatusFechamento.FECHADO) {
            throw new BusinessRuleException("O período " + periodo + " já está fechado.");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        fechamento.fechar(rhFuncionarioId, agora);
        FechamentoPonto salvo = fechamentoRepository.save(fechamento);

        Map<Long, Integer> creditosVencidosPagos = bancoHorasService.liquidarCreditosVencidos(ym.atEndOfMonth());
        List<ResumoMensal> resumos = consolidarResumos(salvo, ym, creditosVencidosPagos);
        ArquivoFechamento arquivo = gerarNovoArquivo(salvo, resumos, 1, null, agora);

        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "FECHAMENTO_PONTO",
                "status",
                StatusFechamento.ABERTO.name(),
                StatusFechamento.FECHADO.name(),
                "Fechamento mensal do período " + periodo
        );

        return FechamentoPontoResponse.fromDomain(
                salvo,
                resumos.stream().map(ResumoMensalResponse::fromDomain).toList(),
                List.of(ArquivoFechamentoResponse.fromDomain(arquivo))
        );
    }

    public FechamentoPontoResponse alterarPeriodoFechado(
            String periodo, String justificativa, Long rhFuncionarioId, Long usuarioLogadoId) {
        YearMonth ym = parsePeriodo(periodo);
        FechamentoPonto fechamento = fechamentoRepository.findByPeriodo(periodo)
                .orElseThrow(() -> new ResourceNotFoundException("Fechamento não encontrado para o período: " + periodo));
        if (fechamento.getStatus() != StatusFechamento.FECHADO) {
            throw new BusinessRuleException("O período " + periodo + " ainda está aberto.");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        AlteracaoPosFechamento alteracao = alteracaoRepository.save(new AlteracaoPosFechamento(
                null,
                fechamento.getId(),
                rhFuncionarioId,
                justificativa.trim(),
                agora
        ));

        Map<Long, Integer> creditosVencidosPagos = bancoHorasService.liquidarCreditosVencidos(ym.atEndOfMonth());
        List<ResumoMensal> resumos = consolidarResumos(fechamento, ym, creditosVencidosPagos);

        int proximaVersao = arquivoRepository.findTopByFechamentoIdOrderByVersaoDesc(fechamento.getId())
                .map(a -> a.getVersao() + 1)
                .orElse(1);
        gerarNovoArquivo(fechamento, resumos, proximaVersao, alteracao.getId(), agora);

        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "ALTERACAO_POS_FECHAMENTO",
                "versao_arquivo",
                String.valueOf(proximaVersao - 1),
                String.valueOf(proximaVersao),
                justificativa.trim()
        );

        return buscarPorPeriodo(periodo);
    }

    public List<FechamentoPontoResponse> listar() {
        return fechamentoRepository.findAll().stream()
                .map(f -> FechamentoPontoResponse.fromDomain(
                        f,
                        resumoRepository.findByFechamentoId(f.getId()).stream()
                                .map(ResumoMensalResponse::fromDomain)
                                .toList(),
                        arquivoRepository.findByFechamentoId(f.getId()).stream()
                                .map(ArquivoFechamentoResponse::fromDomain)
                                .toList()))
                .toList();
    }

    public FechamentoPontoResponse buscarPorPeriodo(String periodo) {
        parsePeriodo(periodo);
        FechamentoPonto fechamento = fechamentoRepository.findByPeriodo(periodo)
                .orElseThrow(() -> new ResourceNotFoundException("Fechamento não encontrado para o período: " + periodo));
        List<ResumoMensalResponse> resumos = resumoRepository.findByFechamentoId(fechamento.getId()).stream()
                .map(ResumoMensalResponse::fromDomain)
                .toList();
        List<ArquivoFechamentoResponse> arquivos = arquivoRepository.findByFechamentoId(fechamento.getId()).stream()
                .map(ArquivoFechamentoResponse::fromDomain)
                .toList();
        return FechamentoPontoResponse.fromDomain(fechamento, resumos, arquivos);
    }

    public ArquivoFechamento obterArquivo(String periodo, Integer versao) {
        parsePeriodo(periodo);
        FechamentoPonto fechamento = fechamentoRepository.findByPeriodo(periodo)
                .orElseThrow(() -> new ResourceNotFoundException("Fechamento não encontrado para o período: " + periodo));
        if (versao != null) {
            return arquivoRepository.findByFechamentoIdAndVersao(fechamento.getId(), versao)
                    .orElseThrow(() -> new ResourceNotFoundException("Arquivo versão " + versao + " não encontrado."));
        }
        return arquivoRepository.findTopByFechamentoIdOrderByVersaoDesc(fechamento.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum arquivo gerado para o período: " + periodo));
    }

    private FechamentoPonto criarAberto(String periodo) {
        int diaUtilLimite = parametroService.obterInteiro(
                ParametroConfiguracaoService.PRAZO_FECHAMENTO_DIA_UTIL, 3);
        LocalDate prazo = DiasUteisHelper.calcularPrazoFechamento(periodo, diaUtilLimite, feriadoRepository);
        return fechamentoRepository.save(new FechamentoPonto(
                null, periodo, prazo, StatusFechamento.ABERTO, null, null));
    }

    private List<ResumoMensal> consolidarResumos(
            FechamentoPonto fechamento, YearMonth ym, Map<Long, Integer> creditosVencidosPagos) {
        LocalDate inicio = ym.atDay(1);
        LocalDate fim = ym.atEndOfMonth();
        List<Funcionario> ativos = funcionarioRepository.findByAtivoTrue();
        List<ResumoMensal> resumos = new ArrayList<>();

        for (Funcionario func : ativos) {
            for (LocalDate d = inicio; !d.isAfter(fim); d = d.plusDays(1)) {
                apuracaoDiariaService.apurarDia(func.getId(), d);
            }
            List<ApuracaoDiaria> apuracoes =
                    apuracaoRepository.findByFuncionarioIdAndDataBetween(func.getId(), inicio, fim);

            int horasNormais = 0;
            int horasExtrasPagas = creditosVencidosPagos.getOrDefault(func.getId(), 0);
            int atrasos = 0;
            int faltasInjustificadas = 0;
            int faltasJustificadas = 0;

            for (ApuracaoDiaria a : apuracoes) {
                horasNormais += a.getHorasTrabalhadasMin();
                atrasos += a.getAtrasoMin();
                if (func.getFormaCompensacao() == FormaCompensacao.PAGAMENTO) {
                    horasExtrasPagas += a.getHorasExtrasMin();
                }
                if (Boolean.TRUE.equals(a.getFalta())) {
                    if (Boolean.TRUE.equals(a.getFaltaJustificada())) {
                        faltasJustificadas++;
                    } else {
                        faltasInjustificadas++;
                    }
                }
            }

            int saldoBanco = bancoHorasService.obterOuCriar(func.getId()).getSaldoMin();
            ResumoMensal resumo = resumoRepository
                    .findByFechamentoIdAndFuncionarioId(fechamento.getId(), func.getId())
                    .orElseGet(ResumoMensal::new);
            resumo.setFechamentoId(fechamento.getId());
            resumo.setFuncionarioId(func.getId());
            resumo.setHorasNormaisMin(horasNormais);
            resumo.setHorasExtrasPagasMin(horasExtrasPagas);
            resumo.setSaldoBancoHorasMin(saldoBanco);
            resumo.setAtrasosMin(atrasos);
            resumo.setFaltasInjustificadas(faltasInjustificadas);
            resumo.setFaltasJustificadas(faltasJustificadas);
            resumos.add(resumoRepository.save(resumo));
        }
        return resumos;
    }

    private ArquivoFechamento gerarNovoArquivo(
            FechamentoPonto fechamento,
            List<ResumoMensal> resumos,
            int versao,
            Long alteracaoId,
            LocalDateTime agora) {
        StringBuilder csv = new StringBuilder();
        csv.append("matricula;nome;periodo;horas_normais_min;horas_extras_pagas_min;saldo_banco_horas_min;atrasos_min;faltas_injustificadas;faltas_justificadas\n");
        for (ResumoMensal r : resumos) {
            Funcionario func = funcionarioRepository.findById(r.getFuncionarioId()).orElse(null);
            String matricula = func != null ? func.getMatricula() : String.valueOf(r.getFuncionarioId());
            String nome = func != null ? func.getNome().replace(";", " ") : "";
            csv.append(matricula).append(';')
                    .append(nome).append(';')
                    .append(fechamento.getPeriodo()).append(';')
                    .append(r.getHorasNormaisMin()).append(';')
                    .append(r.getHorasExtrasPagasMin()).append(';')
                    .append(r.getSaldoBancoHorasMin()).append(';')
                    .append(r.getAtrasosMin()).append(';')
                    .append(r.getFaltasInjustificadas()).append(';')
                    .append(r.getFaltasJustificadas()).append('\n');
        }
        String nomeArquivo = "folha_" + fechamento.getPeriodo() + "_v" + versao + ".csv";
        return arquivoRepository.save(new ArquivoFechamento(
                null, fechamento.getId(), versao, agora, nomeArquivo, csv.toString(), alteracaoId));
    }

    private YearMonth parsePeriodo(String periodo) {
        try {
            return YearMonth.parse(periodo);
        } catch (DateTimeParseException e) {
            throw new BusinessRuleException("Período inválido. Utilize o formato AAAA-MM.");
        }
    }
}
