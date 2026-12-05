package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.MarcacaoEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarcacaoJpaRepository extends JpaRepository<MarcacaoEntity, Long> {
    List<MarcacaoEntity> findByFuncionarioIdOrderByDataHoraAsc(Long funcionarioId);
    List<MarcacaoEntity> findByFuncionarioIdAndDataHoraBetweenOrderByDataHoraAsc(
            Long funcionarioId, LocalDateTime inicio, LocalDateTime fim);
}
