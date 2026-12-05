package br.com.scp.domain.repository;

import br.com.scp.domain.model.ArquivoFechamento;
import java.util.List;
import java.util.Optional;

public interface ArquivoFechamentoRepository {
    ArquivoFechamento save(ArquivoFechamento arquivo);
    List<ArquivoFechamento> findByFechamentoId(Long fechamentoId);
    Optional<ArquivoFechamento> findTopByFechamentoIdOrderByVersaoDesc(Long fechamentoId);
    Optional<ArquivoFechamento> findByFechamentoIdAndVersao(Long fechamentoId, Integer versao);
}
