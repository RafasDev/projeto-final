package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.ResultadoDecisao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "decisoes")
public class DecisaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_solicitacao", nullable = false)
    private Long solicitacaoId;

    @Column(name = "id_decisor", nullable = false)
    private Long decisorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private NivelDecisao nivel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ResultadoDecisao resultado;

    @Column(length = 500)
    private String comentario;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    public static DecisaoEntity fromDomain(Decisao d) {
        DecisaoEntity entity = new DecisaoEntity();
        entity.id = d.getId();
        entity.solicitacaoId = d.getSolicitacaoId();
        entity.decisorId = d.getDecisorId();
        entity.nivel = d.getNivel();
        entity.resultado = d.getResultado();
        entity.comentario = d.getComentario();
        entity.dataHora = d.getDataHora();
        return entity;
    }

    public Decisao toDomain() {
        return new Decisao(id, solicitacaoId, decisorId, nivel, resultado, comentario, dataHora);
    }
}
