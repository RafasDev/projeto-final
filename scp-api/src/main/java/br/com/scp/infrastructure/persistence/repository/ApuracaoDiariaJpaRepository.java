package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.ApuracaoDiariaEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApuracaoDiariaJpaRepository extends JpaRepository<ApuracaoDiariaEntity, Long> {
    Optional<ApuracaoDiariaEntity> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<ApuracaoDiariaEntity> findByFuncionarioIdAndDataBetweenOrderByDataAsc(
            Long funcionarioId, LocalDate inicio, LocalDate fim);
    List<ApuracaoDiariaEntity> findByFuncionarioIdInAndDataBetween(
            List<Long> funcionarioIds, LocalDate inicio, LocalDate fim);
}
