package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Inconsistencia;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.model.enums.TipoInconsistencia;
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
@Table(name = "inconsistencias")
public class InconsistenciaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoInconsistencia tipo;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusInconsistencia status;

    @Column(name = "detectada_em", nullable = false)
    private LocalDateTime detectadaEm;

    public static InconsistenciaEntity fromDomain(Inconsistencia i) {
        InconsistenciaEntity entity = new InconsistenciaEntity();
        entity.id = i.getId();
        entity.funcionarioId = i.getFuncionarioId();
        entity.tipo = i.getTipo();
        entity.data = i.getData();
        entity.descricao = i.getDescricao();
        entity.status = i.getStatus();
        entity.detectadaEm = i.getDetectadaEm();
        return entity;
    }

    public Inconsistencia toDomain() {
        return new Inconsistencia(id, funcionarioId, tipo, data, descricao, status, detectadaEm);
    }
}
