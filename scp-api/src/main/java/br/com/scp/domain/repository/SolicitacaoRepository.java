package br.com.scp.domain.repository;

import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SolicitacaoRepository {
    Solicitacao save(Solicitacao solicitacao);
    Optional<Solicitacao> findById(Long id);
    List<Solicitacao> findAll();
    List<Solicitacao> findByFuncionarioId(Long funcionarioId);
    List<Solicitacao> findByStatus(StatusSolicitacao status);
    List<Solicitacao> findByNivelDecisaoAndStatusIn(NivelDecisao nivel, List<StatusSolicitacao> statuses);
    List<Solicitacao> findPendentesGestorVencidas(LocalDate dataCorte);
    List<Solicitacao> findByFuncionarioIdAndDataReferenciaBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
    List<Solicitacao> findPendentesNoPeriodo(LocalDate inicio, LocalDate fim);
    boolean existsById(Long id);
}
