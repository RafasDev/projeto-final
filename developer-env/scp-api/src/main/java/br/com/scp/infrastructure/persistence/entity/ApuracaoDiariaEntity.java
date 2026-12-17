package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.ApuracaoDiaria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(
        name = "apuracoes_diarias",
        uniqueConstraints = @UniqueConstraint(name = "uk_apuracao_func_data", columnNames = {"id_funcionario", "data"})
)
public class ApuracaoDiariaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "horas_trabalhadas_min", nullable = false)
    private Integer horasTrabalhadasMin;

    @Column(name = "atraso_min", nullable = false)
    private Integer atrasoMin;

    @Column(name = "horas_extras_min", nullable = false)
    private Integer horasExtrasMin;

    @Column(nullable = false)
    private Boolean falta;

    @Column(name = "falta_justificada", nullable = false)
    private Boolean faltaJustificada;

    public static ApuracaoDiariaEntity fromDomain(ApuracaoDiaria a) {
        ApuracaoDiariaEntity entity = new ApuracaoDiariaEntity();
        entity.id = a.getId();
        entity.funcionarioId = a.getFuncionarioId();
        entity.data = a.getData();
        entity.horasTrabalhadasMin = a.getHorasTrabalhadasMin();
        entity.atrasoMin = a.getAtrasoMin();
        entity.horasExtrasMin = a.getHorasExtrasMin();
        entity.falta = a.getFalta();
        entity.faltaJustificada = a.getFaltaJustificada();
        return entity;
    }

    public ApuracaoDiaria toDomain() {
        ApuracaoDiaria apuracao = new ApuracaoDiaria();
        apuracao.setId(id);
        apuracao.setFuncionarioId(funcionarioId);
        apuracao.setData(data);
        apuracao.setHorasTrabalhadasMin(horasTrabalhadasMin);
        apuracao.setAtrasoMin(atrasoMin);
        apuracao.setHorasExtrasMin(horasExtrasMin);
        apuracao.setFalta(falta);
        apuracao.setFaltaJustificada(faltaJustificada);
        return apuracao;
    }
}
