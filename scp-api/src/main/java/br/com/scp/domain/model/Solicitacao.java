package br.com.scp.domain.model;

import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Solicitacao {
    private Long id;
    private Long funcionarioId;
    private TipoSolicitacao tipo;
    private StatusSolicitacao status;
    private LocalDate dataReferencia;
    private String justificativa;
    private TipoMarcacao tipoMarcacao;
    private LocalTime horarioCorreto;
    private Long marcacaoOriginalId;
    private LocalDateTime dataSolicitacao;
    private Long decisorId;
    private String comentarioDecisao;
    private LocalDateTime dataDecisao;

    public Solicitacao() {}

    public Solicitacao(
            Long id,
            Long funcionarioId,
            TipoSolicitacao tipo,
            StatusSolicitacao status,
            LocalDate dataReferencia,
            String justificativa,
            TipoMarcacao tipoMarcacao,
            LocalTime horarioCorreto,
            Long marcacaoOriginalId,
            LocalDateTime dataSolicitacao,
            Long decisorId,
            String comentarioDecisao,
            LocalDateTime dataDecisao) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.tipo = tipo;
        this.status = status;
        this.dataReferencia = dataReferencia;
        this.justificativa = justificativa;
        this.tipoMarcacao = tipoMarcacao;
        this.horarioCorreto = horarioCorreto;
        this.marcacaoOriginalId = marcacaoOriginalId;
        this.dataSolicitacao = dataSolicitacao;
        this.decisorId = decisorId;
        this.comentarioDecisao = comentarioDecisao;
        this.dataDecisao = dataDecisao;
    }

    /**
     * Regra RN10: ninguém pode decidir a própria solicitação, e apenas solicitações pendentes podem ser decididas.
     */
    public void decidir(Long decisorId, boolean aprovada, String comentario, LocalDateTime agora) {
        if (this.status != StatusSolicitacao.PENDENTE) {
            throw new BusinessRuleException("A solicitação já foi decidida e não pode ser alterada.");
        }
        if (this.funcionarioId.equals(decisorId)) {
            throw new BusinessRuleException("O funcionário não pode decidir a própria solicitação.");
        }
        this.decisorId = decisorId;
        this.status = aprovada ? StatusSolicitacao.APROVADA : StatusSolicitacao.REJEITADA;
        this.comentarioDecisao = comentario;
        this.dataDecisao = agora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public TipoSolicitacao getTipo() { return tipo; }
    public void setTipo(TipoSolicitacao tipo) { this.tipo = tipo; }

    public StatusSolicitacao getStatus() { return status; }
    public void setStatus(StatusSolicitacao status) { this.status = status; }

    public LocalDate getDataReferencia() { return dataReferencia; }
    public void setDataReferencia(LocalDate dataReferencia) { this.dataReferencia = dataReferencia; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }

    public TipoMarcacao getTipoMarcacao() { return tipoMarcacao; }
    public void setTipoMarcacao(TipoMarcacao tipoMarcacao) { this.tipoMarcacao = tipoMarcacao; }

    public LocalTime getHorarioCorreto() { return horarioCorreto; }
    public void setHorarioCorreto(LocalTime horarioCorreto) { this.horarioCorreto = horarioCorreto; }

    public Long getMarcacaoOriginalId() { return marcacaoOriginalId; }
    public void setMarcacaoOriginalId(Long marcacaoOriginalId) { this.marcacaoOriginalId = marcacaoOriginalId; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }

    public Long getDecisorId() { return decisorId; }
    public void setDecisorId(Long decisorId) { this.decisorId = decisorId; }

    public String getComentarioDecisao() { return comentarioDecisao; }
    public void setComentarioDecisao(String comentarioDecisao) { this.comentarioDecisao = comentarioDecisao; }

    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public void setDataDecisao(LocalDateTime dataDecisao) { this.dataDecisao = dataDecisao; }
}
