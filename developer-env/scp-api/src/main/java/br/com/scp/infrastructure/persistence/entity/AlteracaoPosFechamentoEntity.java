package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.AlteracaoPosFechamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "alteracoes_pos_fechamento")
public class AlteracaoPosFechamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_fechamento", nullable = false)
    private Long fechamentoId;

    @Column(name = "id_rh", nullable = false)
    private Long rhId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String justificativa;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    public static AlteracaoPosFechamentoEntity fromDomain(AlteracaoPosFechamento a) {
        AlteracaoPosFechamentoEntity entity = new AlteracaoPosFechamentoEntity();
        entity.id = a.getId();
        entity.fechamentoId = a.getFechamentoId();
        entity.rhId = a.getRhId();
        entity.justificativa = a.getJustificativa();
        entity.dataHora = a.getDataHora();
        return entity;
    }

    public AlteracaoPosFechamento toDomain() {
        return new AlteracaoPosFechamento(id, fechamentoId, rhId, justificativa, dataHora);
    }
}
