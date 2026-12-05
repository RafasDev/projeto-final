package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.infrastructure.persistence.entity.ArquivoFechamentoEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArquivoFechamentoJpaRepository extends JpaRepository<ArquivoFechamentoEntity, Long> {
    List<ArquivoFechamentoEntity> findByFechamentoIdOrderByVersaoDesc(Long fechamentoId);
    Optional<ArquivoFechamentoEntity> findTopByFechamentoIdOrderByVersaoDesc(Long fechamentoId);
    Optional<ArquivoFechamentoEntity> findByFechamentoIdAndVersao(Long fechamentoId, Integer versao);
}
