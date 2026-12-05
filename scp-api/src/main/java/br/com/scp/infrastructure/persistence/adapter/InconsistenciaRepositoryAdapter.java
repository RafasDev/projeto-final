package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Inconsistencia;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.repository.InconsistenciaRepository;
import br.com.scp.infrastructure.persistence.entity.InconsistenciaEntity;
import br.com.scp.infrastructure.persistence.repository.InconsistenciaJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InconsistenciaRepositoryAdapter implements InconsistenciaRepository {

    private final InconsistenciaJpaRepository jpaRepository;

    public InconsistenciaRepositoryAdapter(InconsistenciaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Inconsistencia save(Inconsistencia inconsistencia) {
        return jpaRepository.save(InconsistenciaEntity.fromDomain(inconsistencia)).toDomain();
    }

    @Override
    public Optional<Inconsistencia> findById(Long id) {
        return jpaRepository.findById(id).map(InconsistenciaEntity::toDomain);
    }

    @Override
    public List<Inconsistencia> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataDesc(funcionarioId).stream()
                .map(InconsistenciaEntity::toDomain)
                .toList();
    }

    @Override
    public List<Inconsistencia> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data) {
        return jpaRepository.findByFuncionarioIdAndData(funcionarioId, data).stream()
                .map(InconsistenciaEntity::toDomain)
                .toList();
    }

    @Override
    public List<Inconsistencia> findByStatusAndDataBetween(
            StatusInconsistencia status, LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByStatusAndDataBetween(status, inicio, fim).stream()
                .map(InconsistenciaEntity::toDomain)
                .toList();
    }

    @Override
    public List<Inconsistencia> findByStatus(StatusInconsistencia status) {
        return jpaRepository.findByStatusOrderByDataDesc(status).stream()
                .map(InconsistenciaEntity::toDomain)
                .toList();
    }
}
