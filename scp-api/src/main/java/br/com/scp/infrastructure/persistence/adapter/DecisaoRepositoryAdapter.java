package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.infrastructure.persistence.entity.DecisaoEntity;
import br.com.scp.infrastructure.persistence.repository.DecisaoJpaRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class DecisaoRepositoryAdapter implements DecisaoRepository {

    private final DecisaoJpaRepository jpaRepository;

    public DecisaoRepositoryAdapter(DecisaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Decisao save(Decisao decisao) {
        return jpaRepository.save(DecisaoEntity.fromDomain(decisao)).toDomain();
    }

    @Override
    public List<Decisao> findBySolicitacaoId(Long solicitacaoId) {
        return jpaRepository.findBySolicitacaoIdOrderByDataHoraAsc(solicitacaoId).stream()
                .map(DecisaoEntity::toDomain)
                .toList();
    }
}
