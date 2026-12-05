package br.com.scp.domain.repository;

import br.com.scp.domain.model.AutorizacaoHoraExtra;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AutorizacaoHoraExtraRepository {
    AutorizacaoHoraExtra save(AutorizacaoHoraExtra autorizacao);
    Optional<AutorizacaoHoraExtra> findById(Long id);
    Optional<AutorizacaoHoraExtra> findByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
    List<AutorizacaoHoraExtra> findByFuncionarioIdAndDataBetween(Long funcionarioId, LocalDate inicio, LocalDate fim);
    List<AutorizacaoHoraExtra> findByGestorId(Long gestorId);
    List<AutorizacaoHoraExtra> findAll();
}
