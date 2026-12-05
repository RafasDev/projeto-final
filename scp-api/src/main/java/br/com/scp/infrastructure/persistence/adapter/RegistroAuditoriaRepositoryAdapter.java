package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.RegistroAuditoria;
import br.com.scp.domain.repository.RegistroAuditoriaRepository;
import br.com.scp.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import br.com.scp.infrastructure.persistence.repository.RegistroAuditoriaJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class RegistroAuditoriaRepositoryAdapter implements RegistroAuditoriaRepository {

    private final RegistroAuditoriaJpaRepository jpaRepository;

    public RegistroAuditoriaRepositoryAdapter(RegistroAuditoriaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RegistroAuditoria save(RegistroAuditoria registro) {
        return jpaRepository.save(RegistroAuditoriaEntity.fromDomain(registro)).toDomain();
    }

    @Override
    public List<RegistroAuditoria> findWithFilters(
            Long funcionarioAfetadoId, String entidade, LocalDateTime inicio, LocalDateTime fim) {
        return jpaRepository.findWithFilters(funcionarioAfetadoId, entidade, inicio, fim).stream()
                .map(RegistroAuditoriaEntity::toDomain)
                .toList();
    }
}
