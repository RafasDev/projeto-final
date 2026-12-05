package br.com.scp.domain.model;

import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.ResultadoDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Solicitacao {
    private Long id;
    private Long funcionarioId;
    private TipoSolicitacao tipo;
    private LocalDateTime dataSolicitacao;
    private String justificativa;
    private StatusSolicitacao status;
    private NivelDecisao nivelDecisao;
    private LocalDate prazoGestor;
    private List<Decisao> decisoes = new ArrayList<>();

    protected Solicitacao() {}

    protected Solicitacao(
            Long id,
            Long funcionarioId,
            TipoSolicitacao tipo,
            LocalDateTime dataSolicitacao,
            String justificativa,
            StatusSolicitacao status,
            NivelDecisao nivelDecisao,
            LocalDate prazoGestor,
            List<Decisao> decisoes) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.tipo = tipo;
        this.dataSolicitacao = dataSolicitacao;
        this.justificativa = justificativa;
        this.status = status;
        this.nivelDecisao = nivelDecisao;
        this.prazoGestor = prazoGestor;
        if (decisoes != null) {
            this.decisoes = new ArrayList<>(decisoes);
        }
    }

    /**
     * Regra RN10: ninguém decide a própria solicitação.
     */
    public boolean podeDecidir(Long decisorId) {
        return decisorId != null && !this.funcionarioId.equals(decisorId);
    }

    public abstract LocalDate getDataReferencia();

    public Decisao decidir(
            Long decisorId,
            NivelDecisao nivelAtuacao,
            boolean aprovada,
            String comentario,
            LocalDateTime agora) {
        if (this.status != StatusSolicitacao.PENDENTE
                && this.status != StatusSolicitacao.ENCAMINHADA_AO_RH) {
            throw new BusinessRuleException("A solicitação já possui decisão final e não pode ser alterada.");
        }
        if (!podeDecidir(decisorId)) {
            throw new BusinessRuleException("O funcionário não pode decidir a própria solicitação (RN10).");
        }
        if (this.nivelDecisao != nivelAtuacao) {
            throw new BusinessRuleException(
                    "Esta solicitação aguarda decisão no nível " + this.nivelDecisao + ".");
        }

        ResultadoDecisao resultado = aprovada ? ResultadoDecisao.APROVADA : ResultadoDecisao.REJEITADA;
        Decisao decisao = new Decisao(null, this.id, decisorId, nivelAtuacao, resultado, comentario, agora);
        this.decisoes.add(decisao);

        if (aprovada) {
            this.status = StatusSolicitacao.APROVADA;
        } else if (nivelAtuacao == NivelDecisao.GESTOR) {
            // RN12: Ajuste rejeitado pelo gestor é encaminhado ao RH para decisão final.
            this.status = StatusSolicitacao.ENCAMINHADA_AO_RH;
            this.nivelDecisao = NivelDecisao.RH;
        } else {
            this.status = StatusSolicitacao.REJEITADA;
        }
        return decisao;
    }

    public void encaminharAoRH() {
        if (this.status == StatusSolicitacao.PENDENTE && this.nivelDecisao == NivelDecisao.GESTOR) {
            this.status = StatusSolicitacao.ENCAMINHADA_AO_RH;
            this.nivelDecisao = NivelDecisao.RH;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public TipoSolicitacao getTipo() { return tipo; }
    public void setTipo(TipoSolicitacao tipo) { this.tipo = tipo; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }

    public StatusSolicitacao getStatus() { return status; }
    public void setStatus(StatusSolicitacao status) { this.status = status; }

    public NivelDecisao getNivelDecisao() { return nivelDecisao; }
    public void setNivelDecisao(NivelDecisao nivelDecisao) { this.nivelDecisao = nivelDecisao; }

    public LocalDate getPrazoGestor() { return prazoGestor; }
    public void setPrazoGestor(LocalDate prazoGestor) { this.prazoGestor = prazoGestor; }

    public List<Decisao> getDecisoes() { return decisoes; }
    public void setDecisoes(List<Decisao> decisoes) {
        this.decisoes = decisoes != null ? new ArrayList<>(decisoes) : new ArrayList<>();
    }
}
