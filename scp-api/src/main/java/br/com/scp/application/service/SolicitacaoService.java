package br.com.scp.application.service;

import br.com.scp.application.dto.DecisaoSolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.LocalDateTime;
import java.util.List;

public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final MarcacaoRepository marcacaoRepository;

    public SolicitacaoService(
            SolicitacaoRepository solicitacaoRepository,
            FuncionarioRepository funcionarioRepository,
            MarcacaoRepository marcacaoRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.marcacaoRepository = marcacaoRepository;
    }

    public SolicitacaoResponse criar(SolicitacaoRequest request) {
        validarRegrasDeSolicitacao(request);
        Solicitacao solicitacao = new Solicitacao(
                null,
                request.funcionarioId(),
                request.tipo(),
                StatusSolicitacao.PENDENTE,
                request.dataReferencia(),
                request.justificativa().trim(),
                request.tipoMarcacao(),
                request.horarioCorreto(),
                request.marcacaoOriginalId(),
                LocalDateTime.now(),
                null,
                null,
                null
        );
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

    public SolicitacaoResponse atualizar(Long id, SolicitacaoRequest request) {
        Solicitacao existente = obterOuFalhar(id);
        if (existente.getStatus() != StatusSolicitacao.PENDENTE) {
            throw new BusinessRuleException("Apenas solicitações pendentes podem ser editadas.");
        }
        validarRegrasDeSolicitacao(request);

        existente.setFuncionarioId(request.funcionarioId());
        existente.setTipo(request.tipo());
        existente.setDataReferencia(request.dataReferencia());
        existente.setJustificativa(request.justificativa().trim());
        existente.setTipoMarcacao(request.tipoMarcacao());
        existente.setHorarioCorreto(request.horarioCorreto());
        existente.setMarcacaoOriginalId(request.marcacaoOriginalId());

        return SolicitacaoResponse.fromDomain(solicitacaoRepository.save(existente));
    }

    public SolicitacaoResponse decidir(Long id, DecisaoSolicitacaoRequest request) {
        Solicitacao solicitacao = obterOuFalhar(id);
        if (!funcionarioRepository.existsById(request.decisorId())) {
            throw new ResourceNotFoundException("Decisor", request.decisorId());
        }

        solicitacao.decidir(
                request.decisorId(),
                Boolean.TRUE.equals(request.aprovada()),
                request.comentario(),
                LocalDateTime.now()
        );
        Solicitacao salva = solicitacaoRepository.save(solicitacao);

        if (salva.getStatus() == StatusSolicitacao.APROVADA && salva.getTipo() == TipoSolicitacao.AJUSTE) {
            gerarMarcacaoDeAjuste(salva);
        }
        return SolicitacaoResponse.fromDomain(salva);
    }

    public void excluir(Long id) {
        if (!solicitacaoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Solicitação", id);
        }
        solicitacaoRepository.deleteById(id);
    }

    private void gerarMarcacaoDeAjuste(Solicitacao solicitacao) {
        Marcacao ajustada = new Marcacao(
                null,
                solicitacao.getFuncionarioId(),
                solicitacao.getTipoMarcacao(),
                LocalDateTime.of(solicitacao.getDataReferencia(), solicitacao.getHorarioCorreto()),
                "AJUSTE_APROVADO",
                Boolean.TRUE,
                solicitacao.getMarcacaoOriginalId()
        );
        marcacaoRepository.save(ajustada);
    }

    private Solicitacao obterOuFalhar(Long id) {
        return solicitacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitação", id));
    }

    private void validarRegrasDeSolicitacao(SolicitacaoRequest request) {
        if (!funcionarioRepository.existsById(request.funcionarioId())) {
            throw new ResourceNotFoundException("Funcionário", request.funcionarioId());
        }
        if (request.tipo() == TipoSolicitacao.AJUSTE) {
            if (request.tipoMarcacao() == null || request.horarioCorreto() == null) {
                throw new BusinessRuleException(
                        "Para solicitações de ajuste, tipoMarcacao e horarioCorreto são obrigatórios.");
            }
            if (request.marcacaoOriginalId() != null && !marcacaoRepository.existsById(request.marcacaoOriginalId())) {
                throw new ResourceNotFoundException("Marcação original", request.marcacaoOriginalId());
            }
        }
    }
}
