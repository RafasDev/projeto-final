package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.infrastructure.persistence.entity.ApuracaoDiariaEntity;
import br.com.scp.infrastructure.persistence.repository.ApuracaoDiariaJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ApuracaoDiariaRepositoryAdapter implements ApuracaoDiariaRepository {

    private final ApuracaoDiariaJpaRepository jpaRepository;

    public ApuracaoDiariaRepositoryAdapter(ApuracaoDiariaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ApuracaoDiaria save(ApuracaoDiaria apuracao) {
        return jpaRepository.save(ApuracaoDiariaEntity.fromDomain(apuracao)).toDomain();
    }

    @Override
    public Optional<ApuracaoDiaria> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data) {
        return jpaRepository.findByFuncionarioIdAndData(funcionarioId, data).map(ApuracaoDiariaEntity::toDomain);
    }

    @Override
    public List<ApuracaoDiaria> findByFuncionarioIdAndDataBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByFuncionarioIdAndDataBetweenOrderByDataAsc(funcionarioId, inicio, fim).stream()
                .map(ApuracaoDiariaEntity::toDomain)
                .toList();
    }

    @Override
    public List<ApuracaoDiaria> findByFuncionarioIdInAndDataBetween(
            List<Long> funcionarioIds, LocalDate inicio, LocalDate fim) {
        if (funcionarioIds == null || funcionarioIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findByFuncionarioIdInAndDataBetween(funcionarioIds, inicio, fim).stream()
                .map(ApuracaoDiariaEntity::toDomain)
                .toList();
    }
}
