package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.infrastructure.persistence.entity.MarcacaoEntity;
import br.com.scp.infrastructure.persistence.repository.MarcacaoJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MarcacaoRepositoryAdapter implements MarcacaoRepository {

    private final MarcacaoJpaRepository jpaRepository;

    public MarcacaoRepositoryAdapter(MarcacaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Marcacao save(Marcacao marcacao) {
        return jpaRepository.save(MarcacaoEntity.fromDomain(marcacao)).toDomain();
    }

    @Override
    public Optional<Marcacao> findById(Long id) {
        return jpaRepository.findById(id).map(MarcacaoEntity::toDomain);
    }

    @Override
    public List<Marcacao> findAll() {
        return jpaRepository.findAll().stream().map(MarcacaoEntity::toDomain).toList();
    }

    @Override
    public List<Marcacao> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataHoraAsc(funcionarioId).stream()
                .map(MarcacaoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Marcacao> findByFuncionarioIdAndDataHoraBetween(
            Long funcionarioId, LocalDateTime inicio, LocalDateTime fim) {
        return jpaRepository.findByFuncionarioIdAndDataHoraBetweenOrderByDataHoraAsc(funcionarioId, inicio, fim)
                .stream()
                .map(MarcacaoEntity::toDomain)
                .toList();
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
