package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistroAuditoriaJpaRepository extends JpaRepository<RegistroAuditoriaEntity, Long> {
    @Query("""
            SELECT r FROM RegistroAuditoriaEntity r
            WHERE (:funcionarioAfetadoId IS NULL OR r.funcionarioAfetadoId = :funcionarioAfetadoId)
              AND (:entidade IS NULL OR r.entidade = :entidade)
              AND (:inicio IS NULL OR r.dataHora >= :inicio)
              AND (:fim IS NULL OR r.dataHora <= :fim)
            ORDER BY r.dataHora DESC, r.id DESC
            """)
    List<RegistroAuditoriaEntity> findWithFilters(
            @Param("funcionarioAfetadoId") Long funcionarioAfetadoId,
            @Param("entidade") String entidade,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
