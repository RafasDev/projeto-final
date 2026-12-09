package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.ResumoMensalEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumoMensalJpaRepository extends JpaRepository<ResumoMensalEntity, Long> {
    List<ResumoMensalEntity> findByFechamentoId(Long fechamentoId);
    Optional<ResumoMensalEntity> findByFechamentoIdAndFuncionarioId(Long fechamentoId, Long funcionarioId);
}
