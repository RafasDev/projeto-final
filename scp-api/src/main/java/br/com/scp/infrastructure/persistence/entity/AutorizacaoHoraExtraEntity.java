package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.AutorizacaoHoraExtra;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "autorizacoes_hora_extra",
        uniqueConstraints = @UniqueConstraint(name = "uk_autorizacao_func_data", columnNames = {"id_funcionario", "data"})
)
public class AutorizacaoHoraExtraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Column(name = "id_gestor", nullable = false)
    private Long gestorId;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "horas_autorizadas_min", nullable = false)
    private Integer horasAutorizadasMin;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    public static AutorizacaoHoraExtraEntity fromDomain(AutorizacaoHoraExtra a) {
        AutorizacaoHoraExtraEntity entity = new AutorizacaoHoraExtraEntity();
        entity.id = a.getId();
        entity.funcionarioId = a.getFuncionarioId();
        entity.gestorId = a.getGestorId();
        entity.data = a.getData();
        entity.horasAutorizadasMin = a.getHorasAutorizadasMin();
        entity.criadaEm = a.getCriadaEm();
        return entity;
    }

    public AutorizacaoHoraExtra toDomain() {
        return new AutorizacaoHoraExtra(id, funcionarioId, gestorId, data, horasAutorizadasMin, criadaEm);
    }
}
