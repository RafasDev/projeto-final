package br.com.scp.domain.repository;

import br.com.scp.domain.model.AlteracaoPosFechamento;
import java.util.List;

public interface AlteracaoPosFechamentoRepository {
    AlteracaoPosFechamento save(AlteracaoPosFechamento alteracao);
    List<AlteracaoPosFechamento> findByFechamentoId(Long fechamentoId);
}
