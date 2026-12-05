package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Notificacao;
import br.com.scp.domain.repository.NotificacaoRepository;
import br.com.scp.infrastructure.persistence.entity.NotificacaoEntity;
import br.com.scp.infrastructure.persistence.repository.NotificacaoJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class NotificacaoRepositoryAdapter implements NotificacaoRepository {

    private final NotificacaoJpaRepository jpaRepository;

    public NotificacaoRepositoryAdapter(NotificacaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notificacao save(Notificacao notificacao) {
        return jpaRepository.save(NotificacaoEntity.fromDomain(notificacao)).toDomain();
    }

    @Override
    public Optional<Notificacao> findById(Long id) {
        return jpaRepository.findById(id).map(NotificacaoEntity::toDomain);
    }

    @Override
    public List<Notificacao> findByDestinatarioIdOrderByCriadaEmDesc(Long destinatarioId) {
        return jpaRepository.findByDestinatarioIdOrderByCriadaEmDesc(destinatarioId).stream()
                .map(NotificacaoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Notificacao> findByDestinatarioIdAndLidaOrderByCriadaEmDesc(Long destinatarioId, Boolean lida) {
        return jpaRepository.findByDestinatarioIdAndLidaOrderByCriadaEmDesc(destinatarioId, lida).stream()
                .map(NotificacaoEntity::toDomain)
                .toList();
    }
}
