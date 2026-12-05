package br.com.scp.domain.repository;

import br.com.scp.domain.model.ResumoMensal;
import java.util.List;
import java.util.Optional;

public interface ResumoMensalRepository {
    ResumoMensal save(ResumoMensal resumo);
    List<ResumoMensal> findByFechamentoId(Long fechamentoId);
    Optional<ResumoMensal> findByFechamentoIdAndFuncionarioId(Long fechamentoId, Long funcionarioId);
}
