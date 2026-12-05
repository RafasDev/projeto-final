package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.FechamentoPontoEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FechamentoPontoJpaRepository extends JpaRepository<FechamentoPontoEntity, Long> {
    Optional<FechamentoPontoEntity> findByPeriodo(String periodo);
}
