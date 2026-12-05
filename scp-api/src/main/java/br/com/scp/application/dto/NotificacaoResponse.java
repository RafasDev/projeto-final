package br.com.scp.application.dto;

import br.com.scp.domain.model.Notificacao;
import br.com.scp.domain.model.enums.TipoNotificacao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Notificação interna do sistema (RF40)")
public record NotificacaoResponse(
        Long id,
        Long destinatarioId,
        TipoNotificacao tipo,
        String mensagem,
        LocalDateTime criadaEm,
        Boolean lida
) {
    public static NotificacaoResponse fromDomain(Notificacao n) {
        return new NotificacaoResponse(
                n.getId(),
                n.getDestinatarioId(),
                n.getTipo(),
                n.getMensagem(),
                n.getCriadaEm(),
                n.getLida()
        );
    }
}
