package br.com.scp.domain.repository;

import br.com.scp.domain.model.Decisao;
import java.util.List;

public interface DecisaoRepository {
    Decisao save(Decisao decisao);
    List<Decisao> findBySolicitacaoId(Long solicitacaoId);
}
