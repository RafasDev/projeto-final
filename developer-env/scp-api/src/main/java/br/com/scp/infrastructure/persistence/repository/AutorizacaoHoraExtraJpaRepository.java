package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.AutorizacaoHoraExtraEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacaoHoraExtraJpaRepository extends JpaRepository<AutorizacaoHoraExtraEntity, Long> {
    Optional<AutorizacaoHoraExtraEntity> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<AutorizacaoHoraExtraEntity> findByFuncionarioIdAndDataBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
    List<AutorizacaoHoraExtraEntity> findByGestorIdOrderByDataDesc(Long gestorId);
}
