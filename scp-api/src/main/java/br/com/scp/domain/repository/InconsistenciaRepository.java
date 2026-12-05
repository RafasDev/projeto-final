package br.com.scp.domain.repository;

import br.com.scp.domain.model.Inconsistencia;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InconsistenciaRepository {
    Inconsistencia save(Inconsistencia inconsistencia);
    Optional<Inconsistencia> findById(Long id);
    List<Inconsistencia> findByFuncionarioId(Long funcionarioId);
    List<Inconsistencia> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<Inconsistencia> findByStatusAndDataBetween(StatusInconsistencia status, LocalDate inicio, LocalDate fim);
    List<Inconsistencia> findByStatus(StatusInconsistencia status);
}
