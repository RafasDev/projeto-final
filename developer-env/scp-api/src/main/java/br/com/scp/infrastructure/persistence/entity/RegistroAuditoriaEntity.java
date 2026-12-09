package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.RegistroAuditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_auditoria")
public class RegistroAuditoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_usuario")
    private Long usuarioId;

    @Column(name = "id_funcionario_afetado")
    private Long funcionarioAfetadoId;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = 60)
    private String entidade;

    @Column(nullable = false, length = 60)
    private String campo;

    @Column(name = "valor_anterior", columnDefinition = "TEXT")
    private String valorAnterior;

    @Column(name = "valor_novo", columnDefinition = "TEXT")
    private String valorNovo;

    @Column(columnDefinition = "TEXT")
    private String justificativa;

    public static RegistroAuditoriaEntity fromDomain(RegistroAuditoria r) {
        RegistroAuditoriaEntity entity = new RegistroAuditoriaEntity();
        entity.id = r.getId();
        entity.usuarioId = r.getUsuarioId();
        entity.funcionarioAfetadoId = r.getFuncionarioAfetadoId();
        entity.dataHora = r.getDataHora();
        entity.entidade = r.getEntidade();
        entity.campo = r.getCampo();
        entity.valorAnterior = r.getValorAnterior();
        entity.valorNovo = r.getValorNovo();
        entity.justificativa = r.getJustificativa();
        return entity;
    }

    public RegistroAuditoria toDomain() {
        return new RegistroAuditoria(
                id,
                usuarioId,
                funcionarioAfetadoId,
                dataHora,
                entidade,
                campo,
                valorAnterior,
                valorNovo,
                justificativa
        );
    }
}
