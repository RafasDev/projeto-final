package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.JornadaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JornadaJpaRepository extends JpaRepository<JornadaEntity, Long> {
}
