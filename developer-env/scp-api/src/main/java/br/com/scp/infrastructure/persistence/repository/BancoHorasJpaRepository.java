package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.BancoHorasEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BancoHorasJpaRepository extends JpaRepository<BancoHorasEntity, Long> {
}
