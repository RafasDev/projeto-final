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
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final DecisaoRepository decisaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final MarcacaoRepository marcacaoRepository;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final Clock clock;

    public SolicitacaoService(
            SolicitacaoRepository solicitacaoRepository,
            DecisaoRepository decisaoRepository,
            FuncionarioRepository funcionarioRepository,
            MarcacaoRepository marcacaoRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            Clock clock) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.decisaoRepository = decisaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.marcacaoRepository = marcacaoRepository;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.clock = clock;
    }

    public SolicitacaoResponse criar(SolicitacaoRequest request) {
        Funcionario solicitante = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));
        LocalDateTime agora = LocalDateTime.now(clock);

        Solicitacao solicitacao;
        if (request.tipo() == TipoSolicitacao.AJUSTE) {
            if (request.tipoMarcacao() == null || request.horarioCorreto() == null) {
                throw new BusinessRuleException(
                        "Para solicitações de ajuste, tipoMarcacao e horarioCorreto são obrigatórios.");
            }
            if (request.marcacaoOriginalId() == null) {
                boolean jaExisteTipoNoDia = marcacaoRepository
                        .findByFuncionarioIdAndDataHoraBetween(
                                solicitante.getId(),
                                request.dataReferencia().atStartOfDay(),
                                request.dataReferencia().atTime(LocalTime.MAX))
                        .stream()
                        .anyMatch(m -> m.getTipo() == request.tipoMarcacao());

                if (jaExisteTipoNoDia) {
                    throw new BusinessRuleException(
                            "Já existe uma marcação do tipo " + request.tipoMarcacao() + " nesta data.");
                }
            }

            NivelDecisao nivel = (solicitante.getPerfil() == PerfilAcesso.GESTOR
                    || solicitante.getPerfil() == PerfilAcesso.RH
                    || solicitante.getGestorId() == null)
                            ? NivelDecisao.RH
                            : NivelDecisao.GESTOR;

            Ajuste ajuste = new Ajuste();
            ajuste.setFuncionarioId(solicitante.getId());
            ajuste.setDataSolicitacao(agora);
            ajuste.setJustificativa(request.justificativa().trim());
            ajuste.setStatus(StatusSolicitacao.PENDENTE);
            ajuste.setNivelDecisao(nivel);
            ajuste.setDecisoes(List.of());
            ajuste.setDataReferencia(request.dataReferencia());
            ajuste.setTipoMarcacao(request.tipoMarcacao());
            ajuste.setHorarioCorreto(request.horarioCorreto());
            ajuste.setMarcacaoOriginalId(request.marcacaoOriginalId());
            solicitacao = ajuste;
        } else {
            solicitacao = new Ausencia(
                    null,
                    solicitante.getId(),
                    agora,
                    request.justificativa().trim(),
                    StatusSolicitacao.PENDENTE,
                    request.dataReferencia(),
                    List.of());
        }

        return SolicitacaoResponse.fromDomain(solicitacaoRepository.save(solicitacao));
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
            PerfilAcesso perfilDecisor) {
        Solicitacao solicitacao = obterOuFalhar(id);
        if (!solicitacao.podeDecidir(decisorFuncionarioId)) {
            throw new BusinessRuleException("O funcionário não pode decidir a própria solicitação.");
        }
        Funcionario solicitante = funcionarioRepository.findById(solicitacao.getFuncionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", solicitacao.getFuncionarioId()));

        NivelDecisao nivelAtuacao = switch (perfilDecisor) {
            case RH -> NivelDecisao.RH;
            case GESTOR -> {
                if (solicitante.getGestorId() == null || !solicitante.getGestorId().equals(decisorFuncionarioId)) {
                    throw new ForbiddenException("O gestor só pode decidir solicitações da sua própria equipe.");
                }
                yield NivelDecisao.GESTOR;
            }
            case null, default -> throw new ForbiddenException("Apenas Gestor ou RH podem decidir solicitações.");
        };

        LocalDateTime agora = LocalDateTime.now(clock);
        Decisao decisao = solicitacao.decidir(
                decisorFuncionarioId,
                nivelAtuacao,
                Boolean.TRUE.equals(request.aprovada()),
                request.comentario(),
                agora);
        decisao.setSolicitacaoId(solicitacao.getId());
        decisaoRepository.save(decisao);

        if (solicitacao instanceof Ajuste ajuste && solicitacao.getStatus() == StatusSolicitacao.APROVADA) {
            Marcacao gerada = marcacaoRepository.save(ajuste.gerarMarcacao());
            ajuste.setMarcacaoGeradaId(gerada.getId());
        }

        Solicitacao salva = solicitacaoRepository.save(solicitacao);

        if (salva.getStatus() == StatusSolicitacao.APROVADA) {
            apuracaoDiariaService.apurarDia(salva.getFuncionarioId(), salva.getDataReferencia());
        }

        return SolicitacaoResponse.fromDomain(salva);
    }

    private Solicitacao obterOuFalhar(Long id) {
        return solicitacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitação", id));
    }
}