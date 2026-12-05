package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.ArquivoFechamento;
import br.com.scp.domain.repository.ArquivoFechamentoRepository;
import br.com.scp.infrastructure.persistence.entity.ArquivoFechamentoEntity;
import br.com.scp.infrastructure.persistence.repository.ArquivoFechamentoJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ArquivoFechamentoRepositoryAdapter implements ArquivoFechamentoRepository {

    private final ArquivoFechamentoJpaRepository jpaRepository;

    public ArquivoFechamentoRepositoryAdapter(ArquivoFechamentoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ArquivoFechamento save(ArquivoFechamento arquivo) {
        return jpaRepository.save(ArquivoFechamentoEntity.fromDomain(arquivo)).toDomain();
    }

    @Override
    public List<ArquivoFechamento> findByFechamentoId(Long fechamentoId) {
        return jpaRepository.findByFechamentoIdOrderByVersaoDesc(fechamentoId).stream()
                .map(ArquivoFechamentoEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<ArquivoFechamento> findTopByFechamentoIdOrderByVersaoDesc(Long fechamentoId) {
        return jpaRepository.findTopByFechamentoIdOrderByVersaoDesc(fechamentoId)
                .map(ArquivoFechamentoEntity::toDomain);
    }

    @Override
    public Optional<ArquivoFechamento> findByFechamentoIdAndVersao(Long fechamentoId, Integer versao) {
        return jpaRepository.findByFechamentoIdAndVersao(fechamentoId, versao)
                .map(ArquivoFechamentoEntity::toDomain);
    }
}
