package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Feriado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "feriados")
public class FeriadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate data;

    @Column(nullable = false, length = 120)
    private String descricao;

    public static FeriadoEntity fromDomain(Feriado f) {
        FeriadoEntity entity = new FeriadoEntity();
        entity.id = f.getId();
        entity.data = f.getData();
        entity.descricao = f.getDescricao();
        return entity;
    }

    public Feriado toDomain() {
        return new Feriado(id, data, descricao);
    }
}
