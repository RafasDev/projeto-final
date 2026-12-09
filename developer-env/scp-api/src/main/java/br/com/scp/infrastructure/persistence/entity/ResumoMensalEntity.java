package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.ResumoMensal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "resumos_mensais",
        uniqueConstraints = @UniqueConstraint(name = "uk_resumo_fech_func", columnNames = {"id_fechamento", "id_funcionario"})
)
public class ResumoMensalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_fechamento", nullable = false)
    private Long fechamentoId;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Column(name = "horas_normais_min", nullable = false)
    private Integer horasNormaisMin;

    @Column(name = "horas_extras_pagas_min", nullable = false)
    private Integer horasExtrasPagasMin;

    @Column(name = "saldo_banco_horas_min", nullable = false)
    private Integer saldoBancoHorasMin;

    @Column(name = "atrasos_min", nullable = false)
    private Integer atrasosMin;

    @Column(name = "faltas_injustificadas", nullable = false)
    private Integer faltasInjustificadas;

    @Column(name = "faltas_justificadas", nullable = false)
    private Integer faltasJustificadas;

    public static ResumoMensalEntity fromDomain(ResumoMensal r) {
        ResumoMensalEntity entity = new ResumoMensalEntity();
        entity.id = r.getId();
        entity.fechamentoId = r.getFechamentoId();
        entity.funcionarioId = r.getFuncionarioId();
        entity.horasNormaisMin = r.getHorasNormaisMin();
        entity.horasExtrasPagasMin = r.getHorasExtrasPagasMin();
        entity.saldoBancoHorasMin = r.getSaldoBancoHorasMin();
        entity.atrasosMin = r.getAtrasosMin();
        entity.faltasInjustificadas = r.getFaltasInjustificadas();
        entity.faltasJustificadas = r.getFaltasJustificadas();
        return entity;
    }

    public ResumoMensal toDomain() {
        return new ResumoMensal(
                id,
                fechamentoId,
                funcionarioId,
                horasNormaisMin,
                horasExtrasPagasMin,
                saldoBancoHorasMin,
                atrasosMin,
                faltasInjustificadas,
                faltasJustificadas
        );
    }
}
