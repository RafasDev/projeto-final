package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Ausencia;
import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Solicitacao;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "ausencias")
@DiscriminatorValue("AUSENCIA")
@PrimaryKeyJoinColumn(name = "id_solicitacao")
public class AusenciaEntity extends SolicitacaoEntity {

    @Column(name = "data_ausencia", nullable = false)
    private LocalDate dataAusencia;

    public static AusenciaEntity fromDomain(Ausencia a) {
        AusenciaEntity entity = new AusenciaEntity();
        entity.setId(a.getId());
        entity.setFuncionarioId(a.getFuncionarioId());
        entity.setStatus(a.getStatus());
        entity.setNivelDecisao(a.getNivelDecisao());
        entity.setPrazoGestor(a.getPrazoGestor());
        entity.setJustificativa(a.getJustificativa());
        entity.setDataSolicitacao(a.getDataSolicitacao());
        entity.dataAusencia = a.getDataAusencia();
        return entity;
    }

    @Override
    public Solicitacao toDomain(List<Decisao> decisoes) {
        return new Ausencia(
                getId(),
                getFuncionarioId(),
                getDataSolicitacao(),
                getJustificativa(),
                getStatus(),
                dataAusencia,
                decisoes
        );
    }

    public LocalDate getDataAusencia() { return dataAusencia; }
}
