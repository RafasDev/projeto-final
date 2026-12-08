package br.com.scp.application.service;

import br.com.scp.application.dto.DecisaoSolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Ajuste;
import br.com.scp.domain.model.Ausencia;
import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoNotificacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final DecisaoRepository decisaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final FeriadoRepository feriadoRepository;
    private final ParametroConfiguracaoService parametroService;
    private final InconsistenciaService inconsistenciaService;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final NotificacaoService notificacaoService;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public SolicitacaoService(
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
        this.solicitacaoRepository = solicitacaoRepository;
        this.decisaoRepository = decisaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.feriadoRepository = feriadoRepository;
        this.parametroService = parametroService;
        this.inconsistenciaService = inconsistenciaService;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.notificacaoService = notificacaoService;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    public SolicitacaoResponse criar(SolicitacaoRequest request, Long usuarioLogadoId) {
        Funcionario solicitante = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));
        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate hoje = agora.toLocalDate();

        Solicitacao solicitacao;
        if (request.tipo() == TipoSolicitacao.AJUSTE) {
            if (request.tipoMarcacao() == null || request.horarioCorreto() == null) {
                throw new BusinessRuleException(
                        "Para solicitações de ajuste, tipoMarcacao e horarioCorreto são obrigatórios.");
            }
            if (request.marcacaoOriginalId() != null && !marcacaoRepository.existsById(request.marcacaoOriginalId())) {
                throw new ResourceNotFoundException("Marcação original", request.marcacaoOriginalId());
            }

            NivelDecisao nivel = definirNivelInicialAjuste(solicitante, request.dataReferencia(), hoje);
            LocalDate prazoGestor = (nivel == NivelDecisao.GESTOR)
                    ? DiasUteisHelper.somarDiasUteis(
                            hoje,
                            parametroService.obterInteiro(
                                    ParametroConfiguracaoService.PRAZO_DECISAO_GESTOR_DIAS_UTEIS, 2),
                            feriadoRepository)
                    : null;

            solicitacao = new Ajuste(
                    null,
                    solicitante.getId(),
                    agora,
                    request.justificativa().trim(),
                    StatusSolicitacao.PENDENTE,
                    nivel,
                    prazoGestor,
                    List.of(),
                    request.dataReferencia(),
                    request.tipoMarcacao(),
                    request.horarioCorreto(),
                    request.marcacaoOriginalId(),
                    null
            );
        } else {
            // RN11: Ausência só é decidida pelo RH.
            solicitacao = new Ausencia(
                    null,
                    solicitante.getId(),
                    agora,
                    request.justificativa().trim(),
                    StatusSolicitacao.PENDENTE,
                    request.dataReferencia(),
                    List.of()
            );
        }

        Solicitacao salva = solicitacaoRepository.save(solicitacao);
        if (salva.getNivelDecisao() == NivelDecisao.GESTOR && solicitante.getGestorId() != null) {
            notificacaoService.notificar(
                    solicitante.getGestorId(),
                    TipoNotificacao.AJUSTE_PENDENTE,
                    "Novo pedido de ajuste #" + salva.getId() + " de " + solicitante.getNome()
                            + " (prazo até " + salva.getPrazoGestor() + ")."
            );
        } else {
            notificacaoService.notificarTodosRH(
                    TipoNotificacao.SOLICITACAO_ENCAMINHADA,
                    "Nova solicitação #" + salva.getId() + " (" + salva.getTipo() + ") para decisão do RH."
            );
        }

        auditoriaService.registrar(
                usuarioLogadoId,
                solicitante.getId(),
                "SOLICITACAO",
                "criacao",
                null,
                salva.getTipo() + " (" + salva.getNivelDecisao() + ")",
                salva.getJustificativa()
        );
        return SolicitacaoResponse.fromDomain(salva);
    }

    public List<SolicitacaoResponse> listar(Long funcionarioId, StatusSolicitacao status) {
        List<Solicitacao> resultado;
        if (funcionarioId != null) {
            resultado = solicitacaoRepository.findByFuncionarioId(funcionarioId);
        } else if (status != null) {
            resultado = solicitacaoRepository.findByStatus(status);
        } else {
            resultado = solicitacaoRepository.findAll();
        }
        return resultado.stream().map(SolicitacaoResponse::fromDomain).toList();
    }

    public SolicitacaoResponse buscarPorId(Long id) {
        return SolicitacaoResponse.fromDomain(obterOuFalhar(id));
    }

    public SolicitacaoResponse decidir(
            Long id,
            DecisaoSolicitacaoRequest request,
            Long decisorFuncionarioId,
            PerfilAcesso perfilDecisor,
            Long usuarioLogadoId) {
        Solicitacao solicitacao = obterOuFalhar(id);
        if (!solicitacao.podeDecidir(decisorFuncionarioId)) {
            throw new BusinessRuleException("O funcionário não pode decidir a própria solicitação (RN10).");
        }
        Funcionario solicitante = funcionarioRepository.findById(solicitacao.getFuncionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", solicitacao.getFuncionarioId()));

        NivelDecisao nivelAtuacao;
        if (perfilDecisor == PerfilAcesso.RH) {
            nivelAtuacao = NivelDecisao.RH;
        } else if (perfilDecisor == PerfilAcesso.GESTOR) {
            if (solicitante.getGestorId() == null || !solicitante.getGestorId().equals(decisorFuncionarioId)) {
                throw new ForbiddenException("O gestor só pode decidir solicitações da sua própria equipe.");
            }
            nivelAtuacao = NivelDecisao.GESTOR;
        } else {
            throw new ForbiddenException("Apenas Gestor ou RH podem decidir solicitações.");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        String statusAnterior = solicitacao.getStatus().name();
        Decisao decisao = solicitacao.decidir(
                decisorFuncionarioId,
                nivelAtuacao,
                Boolean.TRUE.equals(request.aprovada()),
                request.comentario(),
                agora
        );
        decisao.setSolicitacaoId(solicitacao.getId());
        decisaoRepository.save(decisao);

        if (solicitacao instanceof Ajuste ajuste && solicitacao.getStatus() == StatusSolicitacao.APROVADA) {
            Marcacao gerada = marcacaoRepository.save(ajuste.gerarMarcacao());
            ajuste.setMarcacaoGeradaId(gerada.getId());
        }

        Solicitacao salva = solicitacaoRepository.save(solicitacao);

        if (salva.getStatus() == StatusSolicitacao.APROVADA) {
            if (salva instanceof Ajuste) {
                inconsistenciaService.detectar(salva.getFuncionarioId(), salva.getDataReferencia());
            }
            apuracaoDiariaService.apurarDia(salva.getFuncionarioId(), salva.getDataReferencia());
        } else if (salva.getStatus() == StatusSolicitacao.ENCAMINHADA_AO_RH) {
            notificacaoService.notificarTodosRH(
                    TipoNotificacao.SOLICITACAO_ENCAMINHADA,
                    "Ajuste #" + salva.getId() + " rejeitado pelo gestor e encaminhado ao RH (RN12)."
            );
        }

        notificacaoService.notificar(
                salva.getFuncionarioId(),
                TipoNotificacao.DECISAO_DE_SOLICITACAO,
                "Sua solicitação #" + salva.getId() + " recebeu decisão (" + salva.getStatus() + ")."
        );

        auditoriaService.registrar(
                usuarioLogadoId,
                salva.getFuncionarioId(),
                "SOLICITACAO",
                "status",
                statusAnterior,
                salva.getStatus().name(),
                request.comentario()
        );
        return SolicitacaoResponse.fromDomain(salva);
    }

    /**
     * RN12: encaminha automaticamente ao RH os ajustes não decididos pelo gestor em 2 dias úteis.
     */
    public List<SolicitacaoResponse> encaminharAjustesVencidos() {
        LocalDate hoje = LocalDate.now(clock);
        List<Solicitacao> vencidas = solicitacaoRepository.findPendentesGestorVencidas(hoje);
        for (Solicitacao s : vencidas) {
            String anterior = s.getStatus().name();
            s.encaminharAoRH();
            Solicitacao salva = solicitacaoRepository.save(s);
            notificacaoService.notificarTodosRH(
                    TipoNotificacao.SOLICITACAO_ENCAMINHADA,
                    "Ajuste #" + salva.getId() + " encaminhado automaticamente ao RH por decurso de prazo."
            );
            auditoriaService.registrar(
                    null,
                    salva.getFuncionarioId(),
                    "SOLICITACAO",
                    "status",
                    anterior,
                    salva.getStatus().name(),
                    "Encaminhamento automático ao RH após 2 dias úteis (RN12)"
            );
        }
        return vencidas.stream().map(SolicitacaoResponse::fromDomain).toList();
    }

    private NivelDecisao definirNivelInicialAjuste(Funcionario solicitante, LocalDate dataReferencia, LocalDate hoje) {
        if (solicitante.getPerfil() == PerfilAcesso.GESTOR
                || solicitante.getPerfil() == PerfilAcesso.RH
                || solicitante.getGestorId() == null) {
            return NivelDecisao.RH;
        }
        int limiteDiasUteis = parametroService.obterInteiro(
                ParametroConfiguracaoService.PRAZO_SOLICITACAO_GESTOR_DIAS_UTEIS, 3);
        int diasDecorridos = DiasUteisHelper.contarDiasUteisEntre(dataReferencia, hoje, feriadoRepository);
        return (diasDecorridos > limiteDiasUteis) ? NivelDecisao.RH : NivelDecisao.GESTOR;
    }

    private Solicitacao obterOuFalhar(Long id) {
        return solicitacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitação", id));
    }
}
