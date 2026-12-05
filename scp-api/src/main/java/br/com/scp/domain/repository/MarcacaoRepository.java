package br.com.scp.domain.repository;

import br.com.scp.domain.model.Marcacao;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MarcacaoRepository {
    Marcacao save(Marcacao marcacao);
    Optional<Marcacao> findById(Long id);
    List<Marcacao> findAll();
    List<Marcacao> findByFuncionarioId(Long funcionarioId);
    List<Marcacao> findByFuncionarioIdAndDataHoraBetween(Long funcionarioId, LocalDateTime inicio, LocalDateTime fim);
    boolean existsById(Long id);
    void deleteById(Long id);
}
