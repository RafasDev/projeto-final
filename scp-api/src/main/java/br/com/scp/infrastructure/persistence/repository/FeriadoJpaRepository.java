package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.FeriadoEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeriadoJpaRepository extends JpaRepository<FeriadoEntity, Long> {
    boolean existsByData(LocalDate data);
    List<FeriadoEntity> findByDataBetween(LocalDate inicio, LocalDate fim);
}
