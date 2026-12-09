package br.com.scp.domain.repository;

import br.com.scp.domain.model.Notificacao;
import java.util.List;
import java.util.Optional;

public interface NotificacaoRepository {
    Notificacao save(Notificacao notificacao);
    Optional<Notificacao> findById(Long id);
    List<Notificacao> findByDestinatarioIdOrderByCriadaEmDesc(Long destinatarioId);
    List<Notificacao> findByDestinatarioIdAndLidaOrderByCriadaEmDesc(Long destinatarioId, Boolean lida);
}
