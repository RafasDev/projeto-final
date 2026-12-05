package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Ajuste;
import br.com.scp.domain.model.Ausencia;
import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "solicitacoes")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class SolicitacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "funcionario_id", nullable = false)
    private Long funcionarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusSolicitacao status;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_decisao", nullable = false, length = 15)
    private NivelDecisao nivelDecisao;

    @Column(name = "prazo_gestor")
    private LocalDate prazoGestor;

    @Column(nullable = false, length = 500)
    private String justificativa;

    @Column(name = "data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;

    public static SolicitacaoEntity fromDomain(Solicitacao s) {
        if (s instanceof Ajuste ajuste) {
            return AjusteEntity.fromDomain(ajuste);
        }
        if (s instanceof Ausencia ausencia) {
            return AusenciaEntity.fromDomain(ausencia);
        }
        throw new IllegalArgumentException("Tipo de solicitação não suportado: " + s.getClass().getName());
    }

    public abstract Solicitacao toDomain(List<Decisao> decisoes);

    public Long getId() { return id; }
    protected void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    protected void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public StatusSolicitacao getStatus() { return status; }
    protected void setStatus(StatusSolicitacao status) { this.status = status; }

    public NivelDecisao getNivelDecisao() { return nivelDecisao; }
    protected void setNivelDecisao(NivelDecisao nivelDecisao) { this.nivelDecisao = nivelDecisao; }

    public LocalDate getPrazoGestor() { return prazoGestor; }
    protected void setPrazoGestor(LocalDate prazoGestor) { this.prazoGestor = prazoGestor; }

    public String getJustificativa() { return justificativa; }
    protected void setJustificativa(String justificativa) { this.justificativa = justificativa; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    protected void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }
}
