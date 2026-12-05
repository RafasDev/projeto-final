package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.AutorizacaoHoraExtra;
import br.com.scp.domain.repository.AutorizacaoHoraExtraRepository;
import br.com.scp.infrastructure.persistence.entity.AutorizacaoHoraExtraEntity;
import br.com.scp.infrastructure.persistence.repository.AutorizacaoHoraExtraJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AutorizacaoHoraExtraRepositoryAdapter implements AutorizacaoHoraExtraRepository {

    private final AutorizacaoHoraExtraJpaRepository jpaRepository;

    public AutorizacaoHoraExtraRepositoryAdapter(AutorizacaoHoraExtraJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AutorizacaoHoraExtra save(AutorizacaoHoraExtra autorizacao) {
        return jpaRepository.save(AutorizacaoHoraExtraEntity.fromDomain(autorizacao)).toDomain();
    }

    @Override
    public Optional<AutorizacaoHoraExtra> findById(Long id) {
        return jpaRepository.findById(id).map(AutorizacaoHoraExtraEntity::toDomain);
    }

    @Override
    public Optional<AutorizacaoHoraExtra> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data) {
        return jpaRepository.findByFuncionarioIdAndData(funcionarioId, data)
                .map(AutorizacaoHoraExtraEntity::toDomain);
    }

    @Override
    public List<AutorizacaoHoraExtra> findByFuncionarioIdAndDataBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByFuncionarioIdAndDataBetween(funcionarioId, inicio, fim).stream()
                .map(AutorizacaoHoraExtraEntity::toDomain)
                .toList();
    }

    @Override
    public List<AutorizacaoHoraExtra> findByGestorId(Long gestorId) {
        return jpaRepository.findByGestorIdOrderByDataDesc(gestorId).stream()
                .map(AutorizacaoHoraExtraEntity::toDomain)
                .toList();
    }

    @Override
    public List<AutorizacaoHoraExtra> findAll() {
        return jpaRepository.findAll().stream().map(AutorizacaoHoraExtraEntity::toDomain).toList();
    }
}
