package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.repository.FeriadoRepository;
import br.com.scp.infrastructure.persistence.entity.FeriadoEntity;
import br.com.scp.infrastructure.persistence.repository.FeriadoJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class FeriadoRepositoryAdapter implements FeriadoRepository {

    private final FeriadoJpaRepository jpaRepository;

    public FeriadoRepositoryAdapter(FeriadoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Feriado save(Feriado feriado) {
        return jpaRepository.save(FeriadoEntity.fromDomain(feriado)).toDomain();
    }

    @Override
    public Optional<Feriado> findById(Long id) {
        return jpaRepository.findById(id).map(FeriadoEntity::toDomain);
    }

    @Override
    public List<Feriado> findAll() {
        return jpaRepository.findAll().stream().map(FeriadoEntity::toDomain).toList();
    }

    @Override
    public List<Feriado> findByDataBetween(LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByDataBetween(inicio, fim).stream()
                .map(FeriadoEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsByData(LocalDate data) {
        return jpaRepository.existsByData(data);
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
