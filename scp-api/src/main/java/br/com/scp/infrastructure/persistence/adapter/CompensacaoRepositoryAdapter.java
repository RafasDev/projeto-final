package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Compensacao;
import br.com.scp.domain.repository.CompensacaoRepository;
import br.com.scp.infrastructure.persistence.entity.CompensacaoEntity;
import br.com.scp.infrastructure.persistence.repository.CompensacaoJpaRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class CompensacaoRepositoryAdapter implements CompensacaoRepository {

    private final CompensacaoJpaRepository jpaRepository;

    public CompensacaoRepositoryAdapter(CompensacaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Compensacao save(Compensacao compensacao) {
        return jpaRepository.save(CompensacaoEntity.fromDomain(compensacao)).toDomain();
    }

    @Override
    public List<Compensacao> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataDesc(funcionarioId).stream()
                .map(CompensacaoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Compensacao> findByFuncionarioIdAndDataBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByFuncionarioIdAndDataBetween(funcionarioId, inicio, fim).stream()
                .map(CompensacaoEntity::toDomain)
                .toList();
    }
}
