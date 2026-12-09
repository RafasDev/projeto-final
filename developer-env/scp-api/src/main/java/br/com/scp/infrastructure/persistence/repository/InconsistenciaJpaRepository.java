package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.infrastructure.persistence.entity.InconsistenciaEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InconsistenciaJpaRepository extends JpaRepository<InconsistenciaEntity, Long> {
    List<InconsistenciaEntity> findByFuncionarioIdOrderByDataDesc(Long funcionarioId);
    List<InconsistenciaEntity> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<InconsistenciaEntity> findByStatusAndDataBetween(StatusInconsistencia status, LocalDate inicio, LocalDate fim);
    List<InconsistenciaEntity> findByStatusOrderByDataDesc(StatusInconsistencia status);
}
