package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.NotificacaoEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoJpaRepository extends JpaRepository<NotificacaoEntity, Long> {
    List<NotificacaoEntity> findByDestinatarioIdOrderByCriadaEmDesc(Long destinatarioId);
    List<NotificacaoEntity> findByDestinatarioIdAndLidaOrderByCriadaEmDesc(Long destinatarioId, Boolean lida);
}
