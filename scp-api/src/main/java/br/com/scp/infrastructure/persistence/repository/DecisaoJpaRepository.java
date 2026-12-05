package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.DecisaoEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisaoJpaRepository extends JpaRepository<DecisaoEntity, Long> {
    List<DecisaoEntity> findBySolicitacaoIdOrderByDataHoraAsc(Long solicitacaoId);
}
