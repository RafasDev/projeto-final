package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Compensacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "compensacoes")
public class CompensacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Column(name = "id_rh", nullable = false)
    private Long rhId;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "horas_min", nullable = false)
    private Integer horasMin;

    public static CompensacaoEntity fromDomain(Compensacao c) {
        CompensacaoEntity entity = new CompensacaoEntity();
        entity.id = c.getId();
        entity.funcionarioId = c.getFuncionarioId();
        entity.rhId = c.getRhId();
        entity.data = c.getData();
        entity.horasMin = c.getHorasMin();
        return entity;
    }

    public Compensacao toDomain() {
        return new Compensacao(id, funcionarioId, rhId, data, horasMin);
    }
}
