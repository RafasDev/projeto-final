package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.ParametroConfiguracaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroConfiguracaoJpaRepository extends JpaRepository<ParametroConfiguracaoEntity, String> {
}
