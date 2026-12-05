package br.com.scp.domain.repository;

import br.com.scp.domain.model.Jornada;
import java.util.List;
import java.util.Optional;

public interface JornadaRepository {
    Jornada save(Jornada jornada);
    Optional<Jornada> findById(Long id);
    List<Jornada> findAll();
    boolean existsById(Long id);
    void deleteById(Long id);
}
