package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.persistence.entity.FuncionarioEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionarioJpaRepository extends JpaRepository<FuncionarioEntity, Long> {
    List<FuncionarioEntity> findByGestorId(Long gestorId);
    List<FuncionarioEntity> findByPerfilAndAtivoTrue(PerfilAcesso perfil);
    List<FuncionarioEntity> findByAtivoTrue();
    boolean existsByMatriculaIgnoreCase(String matricula);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByJornadaId(Long jornadaId);
}
