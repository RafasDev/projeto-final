package br.com.scp.domain.repository;

import br.com.scp.domain.model.ApuracaoDiaria;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ApuracaoDiariaRepository {
    ApuracaoDiaria save(ApuracaoDiaria apuracao);
    Optional<ApuracaoDiaria> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<ApuracaoDiaria> findByFuncionarioIdAndDataBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
    List<ApuracaoDiaria> findByFuncionarioIdInAndDataBetween(List<Long> funcionarioIds, LocalDate inicio, LocalDate fim);
}
