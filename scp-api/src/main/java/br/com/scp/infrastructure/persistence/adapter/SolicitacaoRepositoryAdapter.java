package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.repository.SolicitacaoRepository;
import br.com.scp.infrastructure.persistence.entity.DecisaoEntity;
import br.com.scp.infrastructure.persistence.entity.SolicitacaoEntity;
import br.com.scp.infrastructure.persistence.repository.DecisaoJpaRepository;
import br.com.scp.infrastructure.persistence.repository.SolicitacaoJpaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitacaoRepositoryAdapter implements SolicitacaoRepository {

    private final SolicitacaoJpaRepository jpaRepository;
    private final DecisaoJpaRepository decisaoJpaRepository;

    public SolicitacaoRepositoryAdapter(
            SolicitacaoJpaRepository jpaRepository, DecisaoJpaRepository decisaoJpaRepository) {
        this.jpaRepository = jpaRepository;
        this.decisaoJpaRepository = decisaoJpaRepository;
    }

    @Override
    public Solicitacao save(Solicitacao solicitacao) {
        SolicitacaoEntity saved = jpaRepository.save(SolicitacaoEntity.fromDomain(solicitacao));
        List<Decisao> decisoes = decisaoJpaRepository.findBySolicitacaoIdOrderByDataHoraAsc(saved.getId()).stream()
                .map(DecisaoEntity::toDomain)
                .toList();
        return saved.toDomain(decisoes);
    }

    @Override
    public Optional<Solicitacao> findById(Long id) {
        return jpaRepository.findById(id).map(this::mapWithDecisoes);
    }

    @Override
    public List<Solicitacao> findAll() {
        return jpaRepository.findAll().stream().map(this::mapWithDecisoes).toList();
    }

    @Override
    public List<Solicitacao> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataSolicitacaoDesc(funcionarioId).stream()
                .map(this::mapWithDecisoes)
                .toList();
    }

    @Override
    public List<Solicitacao> findByStatus(StatusSolicitacao status) {
        return jpaRepository.findByStatusOrderByDataSolicitacaoDesc(status).stream()
                .map(this::mapWithDecisoes)
                .toList();
    }

    @Override
    public List<Solicitacao> findByNivelDecisaoAndStatusIn(NivelDecisao nivel, List<StatusSolicitacao> statuses) {
        return jpaRepository.findByNivelDecisaoAndStatusInOrderByDataSolicitacaoDesc(nivel, statuses).stream()
                .map(this::mapWithDecisoes)
                .toList();
    }

    @Override
    public List<Solicitacao> findPendentesGestorVencidas(LocalDate dataCorte) {
        return jpaRepository
                .findByPrazoGestorBeforeAndStatusAndNivelDecisao(
                        dataCorte, StatusSolicitacao.PENDENTE, NivelDecisao.GESTOR)
                .stream()
                .map(this::mapWithDecisoes)
                .toList();
    }

    @Override
    public List<Solicitacao> findByFuncionarioIdAndDataReferenciaBetween(
            Long funcionarioId, LocalDate inicio, LocalDate fim) {
        List<Solicitacao> result = new ArrayList<>();
        jpaRepository.findAjustesByFuncionarioAndPeriodo(funcionarioId, inicio, fim)
                .forEach(e -> result.add(mapWithDecisoes(e)));
        jpaRepository.findAusenciasByFuncionarioAndPeriodo(funcionarioId, inicio, fim)
                .forEach(e -> result.add(mapWithDecisoes(e)));
        return result;
    }

    @Override
    public List<Solicitacao> findPendentesNoPeriodo(LocalDate inicio, LocalDate fim) {
        List<StatusSolicitacao> pendentes = List.of(StatusSolicitacao.PENDENTE, StatusSolicitacao.ENCAMINHADA_AO_RH);
        List<Solicitacao> result = new ArrayList<>();
        jpaRepository.findAjustesPendentesNoPeriodo(pendentes, inicio, fim)
                .forEach(e -> result.add(mapWithDecisoes(e)));
        jpaRepository.findAusenciasPendentesNoPeriodo(pendentes, inicio, fim)
                .forEach(e -> result.add(mapWithDecisoes(e)));
        return result;
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    private Solicitacao mapWithDecisoes(SolicitacaoEntity entity) {
        List<Decisao> decisoes = decisaoJpaRepository.findBySolicitacaoIdOrderByDataHoraAsc(entity.getId()).stream()
                .map(DecisaoEntity::toDomain)
                .toList();
        return entity.toDomain(decisoes);
    }
}
