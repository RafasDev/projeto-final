package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.CompensacaoEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompensacaoJpaRepository extends JpaRepository<CompensacaoEntity, Long> {
    List<CompensacaoEntity> findByFuncionarioIdOrderByDataDesc(Long funcionarioId);
    List<CompensacaoEntity> findByFuncionarioIdAndDataBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
}
