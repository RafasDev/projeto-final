package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.infrastructure.persistence.entity.JornadaEntity;
import br.com.scp.infrastructure.persistence.repository.JornadaJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JornadaRepositoryAdapter implements JornadaRepository {

    private final JornadaJpaRepository jpaRepository;

    public JornadaRepositoryAdapter(JornadaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Jornada save(Jornada jornada) {
        return jpaRepository.save(JornadaEntity.fromDomain(jornada)).toDomain();
    }

    @Override
    public Optional<Jornada> findById(Long id) {
        return jpaRepository.findById(id).map(JornadaEntity::toDomain);
    }

    @Override
    public List<Jornada> findAll() {
        return jpaRepository.findAll().stream().map(JornadaEntity::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
