package br.com.scp.domain.repository;

import br.com.scp.domain.model.FechamentoPonto;
import java.util.List;
import java.util.Optional;

public interface FechamentoPontoRepository {
    FechamentoPonto save(FechamentoPonto fechamento);
    Optional<FechamentoPonto> findById(Long id);
    Optional<FechamentoPonto> findByPeriodo(String periodo);
    List<FechamentoPonto> findAll();
}
