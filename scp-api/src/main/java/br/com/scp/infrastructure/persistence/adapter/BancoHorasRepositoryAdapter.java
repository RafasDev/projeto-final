package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.infrastructure.persistence.entity.BancoHorasEntity;
import br.com.scp.infrastructure.persistence.repository.BancoHorasJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class BancoHorasRepositoryAdapter implements BancoHorasRepository {

    private final BancoHorasJpaRepository jpaRepository;

    public BancoHorasRepositoryAdapter(BancoHorasJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public BancoHoras save(BancoHoras bancoHoras) {
        return jpaRepository.save(BancoHorasEntity.fromDomain(bancoHoras)).toDomain();
    }

    @Override
    public Optional<BancoHoras> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findById(funcionarioId).map(BancoHorasEntity::toDomain);
    }
}
