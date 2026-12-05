package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.BancoHoras;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "banco_horas")
public class BancoHorasEntity {

    @Id
    @Column(name = "id_funcionario")
    private Long funcionarioId;

    @Column(name = "saldo_min", nullable = false)
    private Integer saldoMin;

    public static BancoHorasEntity fromDomain(BancoHoras b) {
        BancoHorasEntity entity = new BancoHorasEntity();
        entity.funcionarioId = b.getFuncionarioId();
        entity.saldoMin = b.getSaldoMin();
        return entity;
    }

    public BancoHoras toDomain() {
        return new BancoHoras(funcionarioId, saldoMin);
    }
}
