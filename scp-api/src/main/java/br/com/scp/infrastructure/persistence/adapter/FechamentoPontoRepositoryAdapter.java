package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.FechamentoPonto;
import br.com.scp.domain.repository.FechamentoPontoRepository;
import br.com.scp.infrastructure.persistence.entity.FechamentoPontoEntity;
import br.com.scp.infrastructure.persistence.repository.FechamentoPontoJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class FechamentoPontoRepositoryAdapter implements FechamentoPontoRepository {

    private final FechamentoPontoJpaRepository jpaRepository;

    public FechamentoPontoRepositoryAdapter(FechamentoPontoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public FechamentoPonto save(FechamentoPonto fechamento) {
        return jpaRepository.save(FechamentoPontoEntity.fromDomain(fechamento)).toDomain();
    }

    @Override
    public Optional<FechamentoPonto> findById(Long id) {
        return jpaRepository.findById(id).map(FechamentoPontoEntity::toDomain);
    }

    @Override
    public Optional<FechamentoPonto> findByPeriodo(String periodo) {
        return jpaRepository.findByPeriodo(periodo).map(FechamentoPontoEntity::toDomain);
    }

    @Override
    public List<FechamentoPonto> findAll() {
        return jpaRepository.findAll().stream().map(FechamentoPontoEntity::toDomain).toList();
    }
}
