package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Notificacao;
import br.com.scp.domain.model.enums.TipoNotificacao;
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
@Table(name = "notificacoes")
public class NotificacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_destinatario", nullable = false)
    private Long destinatarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoNotificacao tipo;

    @Column(nullable = false, length = 300)
    private String mensagem;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @Column(nullable = false)
    private Boolean lida;

    public static NotificacaoEntity fromDomain(Notificacao n) {
        NotificacaoEntity entity = new NotificacaoEntity();
        entity.id = n.getId();
        entity.destinatarioId = n.getDestinatarioId();
        entity.tipo = n.getTipo();
        entity.mensagem = n.getMensagem();
        entity.criadaEm = n.getCriadaEm();
        entity.lida = n.getLida();
        return entity;
    }

    public Notificacao toDomain() {
        return new Notificacao(id, destinatarioId, tipo, mensagem, criadaEm, lida);
    }
}
