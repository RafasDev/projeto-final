package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.FechamentoPonto;
import br.com.scp.domain.model.enums.StatusFechamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fechamentos_ponto")
public class FechamentoPontoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 7)
    private String periodo;

    @Column(nullable = false)
    private LocalDate prazo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusFechamento status;

    @Column(name = "fechado_em")
    private LocalDateTime fechadoEm;

    @Column(name = "id_rh")
    private Long rhId;

    public static FechamentoPontoEntity fromDomain(FechamentoPonto f) {
        FechamentoPontoEntity entity = new FechamentoPontoEntity();
        entity.id = f.getId();
        entity.periodo = f.getPeriodo();
        entity.prazo = f.getPrazo();
        entity.status = f.getStatus();
        entity.fechadoEm = f.getFechadoEm();
        entity.rhId = f.getRhId();
        return entity;
    }

    public FechamentoPonto toDomain() {
        return new FechamentoPonto(id, periodo, prazo, status, fechadoEm, rhId);
    }
}
