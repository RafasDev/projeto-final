package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.AlteracaoPosFechamentoEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlteracaoPosFechamentoJpaRepository extends JpaRepository<AlteracaoPosFechamentoEntity, Long> {
    List<AlteracaoPosFechamentoEntity> findByFechamentoIdOrderByDataHoraDesc(Long fechamentoId);
}
