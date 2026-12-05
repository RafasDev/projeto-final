package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.infrastructure.persistence.entity.AjusteEntity;
import br.com.scp.infrastructure.persistence.entity.AusenciaEntity;
import br.com.scp.infrastructure.persistence.entity.SolicitacaoEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitacaoJpaRepository extends JpaRepository<SolicitacaoEntity, Long> {
    List<SolicitacaoEntity> findByFuncionarioIdOrderByDataSolicitacaoDesc(Long funcionarioId);
    List<SolicitacaoEntity> findByStatusOrderByDataSolicitacaoDesc(StatusSolicitacao status);
    List<SolicitacaoEntity> findByNivelDecisaoAndStatusInOrderByDataSolicitacaoDesc(
            NivelDecisao nivelDecisao, List<StatusSolicitacao> statuses);
    List<SolicitacaoEntity> findByPrazoGestorBeforeAndStatusAndNivelDecisao(
            LocalDate dataCorte, StatusSolicitacao status, NivelDecisao nivelDecisao);

    @Query("SELECT a FROM AjusteEntity a WHERE a.funcionarioId = :funcionarioId AND a.dataReferencia BETWEEN :inicio AND :fim")
    List<AjusteEntity> findAjustesByFuncionarioAndPeriodo(
            @Param("funcionarioId") Long funcionarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("SELECT u FROM AusenciaEntity u WHERE u.funcionarioId = :funcionarioId AND u.dataAusencia BETWEEN :inicio AND :fim")
    List<AusenciaEntity> findAusenciasByFuncionarioAndPeriodo(
            @Param("funcionarioId") Long funcionarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("SELECT a FROM AjusteEntity a WHERE a.status IN :statuses AND a.dataReferencia BETWEEN :inicio AND :fim")
    List<AjusteEntity> findAjustesPendentesNoPeriodo(
            @Param("statuses") List<StatusSolicitacao> statuses, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("SELECT u FROM AusenciaEntity u WHERE u.status IN :statuses AND u.dataAusencia BETWEEN :inicio AND :fim")
    List<AusenciaEntity> findAusenciasPendentesNoPeriodo(
            @Param("statuses") List<StatusSolicitacao> statuses, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
