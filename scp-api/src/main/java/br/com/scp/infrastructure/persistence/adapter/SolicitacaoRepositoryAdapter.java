package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.repository.SolicitacaoRepository;
import br.com.scp.infrastructure.persistence.entity.SolicitacaoEntity;
import br.com.scp.infrastructure.persistence.repository.SolicitacaoJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitacaoRepositoryAdapter implements SolicitacaoRepository {

    private final SolicitacaoJpaRepository jpaRepository;

    public SolicitacaoRepositoryAdapter(SolicitacaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Solicitacao save(Solicitacao solicitacao) {
        return jpaRepository.save(SolicitacaoEntity.fromDomain(solicitacao)).toDomain();
    }

    @Override
    public Optional<Solicitacao> findById(Long id) {
        return jpaRepository.findById(id).map(SolicitacaoEntity::toDomain);
    }

    @Override
    public List<Solicitacao> findAll() {
        return jpaRepository.findAll().stream().map(SolicitacaoEntity::toDomain).toList();
    }

    @Override
    public List<Solicitacao> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataSolicitacaoDesc(funcionarioId).stream()
                .map(SolicitacaoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Solicitacao> findByStatus(StatusSolicitacao status) {
        return jpaRepository.findByStatusOrderByDataSolicitacaoDesc(status).stream()
                .map(SolicitacaoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Solicitacao> findByFuncionarioIdAndDataReferenciaBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim) {
        return jpaRepository.findByFuncionarioIdAndDataReferenciaBetween(funcionarioId, inicio, fim).stream()
                .map(SolicitacaoEntity::toDomain)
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
