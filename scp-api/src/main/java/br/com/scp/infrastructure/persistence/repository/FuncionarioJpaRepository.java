package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.FuncionarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionarioJpaRepository extends JpaRepository<FuncionarioEntity, Long> {
    boolean existsByMatriculaIgnoreCase(String matricula);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByJornadaId(Long jornadaId);
}
