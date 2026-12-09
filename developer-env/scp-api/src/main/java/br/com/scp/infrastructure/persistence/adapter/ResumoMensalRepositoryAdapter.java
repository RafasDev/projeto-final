package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.ResumoMensal;
import br.com.scp.domain.repository.ResumoMensalRepository;
import br.com.scp.infrastructure.persistence.entity.ResumoMensalEntity;
import br.com.scp.infrastructure.persistence.repository.ResumoMensalJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ResumoMensalRepositoryAdapter implements ResumoMensalRepository {

    private final ResumoMensalJpaRepository jpaRepository;

    public ResumoMensalRepositoryAdapter(ResumoMensalJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ResumoMensal save(ResumoMensal resumo) {
        return jpaRepository.save(ResumoMensalEntity.fromDomain(resumo)).toDomain();
    }

    @Override
    public List<ResumoMensal> findByFechamentoId(Long fechamentoId) {
        return jpaRepository.findByFechamentoId(fechamentoId).stream()
                .map(ResumoMensalEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<ResumoMensal> findByFechamentoIdAndFuncionarioId(Long fechamentoId, Long funcionarioId) {
        return jpaRepository.findByFechamentoIdAndFuncionarioId(fechamentoId, funcionarioId)
                .map(ResumoMensalEntity::toDomain);
    }
}
