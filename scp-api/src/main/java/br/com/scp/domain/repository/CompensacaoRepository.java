package br.com.scp.domain.repository;

import br.com.scp.domain.model.Compensacao;
import java.time.LocalDate;
import java.util.List;

public interface CompensacaoRepository {
    Compensacao save(Compensacao compensacao);
    List<Compensacao> findByFuncionarioId(Long funcionarioId);
    List<Compensacao> findByFuncionarioIdAndDataBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
}
