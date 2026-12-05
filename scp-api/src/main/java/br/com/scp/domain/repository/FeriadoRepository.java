package br.com.scp.domain.repository;

import br.com.scp.domain.model.Feriado;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FeriadoRepository {
    Feriado save(Feriado feriado);
    Optional<Feriado> findById(Long id);
    List<Feriado> findAll();
    List<Feriado> findByDataBetween(LocalDate inicio, LocalDate fim);
    boolean existsByData(LocalDate data);
    boolean existsById(Long id);
    void deleteById(Long id);
}
