package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.AlteracaoPosFechamento;
import br.com.scp.domain.repository.AlteracaoPosFechamentoRepository;
import br.com.scp.infrastructure.persistence.entity.AlteracaoPosFechamentoEntity;
import br.com.scp.infrastructure.persistence.repository.AlteracaoPosFechamentoJpaRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class AlteracaoPosFechamentoRepositoryAdapter implements AlteracaoPosFechamentoRepository {

    private final AlteracaoPosFechamentoJpaRepository jpaRepository;

    public AlteracaoPosFechamentoRepositoryAdapter(AlteracaoPosFechamentoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AlteracaoPosFechamento save(AlteracaoPosFechamento alteracao) {
        return jpaRepository.save(AlteracaoPosFechamentoEntity.fromDomain(alteracao)).toDomain();
    }

    @Override
    public List<AlteracaoPosFechamento> findByFechamentoId(Long fechamentoId) {
        return jpaRepository.findByFechamentoIdOrderByDataHoraDesc(fechamentoId).stream()
                .map(AlteracaoPosFechamentoEntity::toDomain)
                .toList();
    }
}
