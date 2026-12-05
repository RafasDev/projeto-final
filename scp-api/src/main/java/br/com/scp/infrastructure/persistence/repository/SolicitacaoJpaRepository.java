package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.infrastructure.persistence.entity.SolicitacaoEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoJpaRepository extends JpaRepository<SolicitacaoEntity, Long> {
    List<SolicitacaoEntity> findByFuncionarioIdOrderByDataSolicitacaoDesc(Long funcionarioId);
    List<SolicitacaoEntity> findByStatusOrderByDataSolicitacaoDesc(StatusSolicitacao status);
    List<SolicitacaoEntity> findByFuncionarioIdAndDataReferenciaBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim);
}
