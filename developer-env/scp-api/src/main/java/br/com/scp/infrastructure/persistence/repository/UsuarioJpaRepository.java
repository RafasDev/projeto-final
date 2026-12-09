package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.persistence.entity.UsuarioEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByLoginIgnoreCase(String login);
    Optional<UsuarioEntity> findByFuncionarioId(Long funcionarioId);
    List<UsuarioEntity> findByPerfilAndAtivoTrue(PerfilAcesso perfil);
    boolean existsByLoginIgnoreCase(String login);
    boolean existsByFuncionarioId(Long funcionarioId);
}
