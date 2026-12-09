package br.com.scp.domain.repository;

import br.com.scp.domain.model.LancamentoBancoHoras;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LancamentoBancoHorasRepository {
    LancamentoBancoHoras save(LancamentoBancoHoras lancamento);
    List<LancamentoBancoHoras> findByFuncionarioId(Long funcionarioId);
    List<LancamentoBancoHoras> findCreditosAbertosParaCompensacao(Long funcionarioId, LocalDate referencia);
    List<LancamentoBancoHoras> findCreditosVencidosNaoPagos(LocalDate dataLimite);
    Optional<LancamentoBancoHoras> findCreditoByFuncionarioIdAndData(Long funcionarioId, LocalDate data);
}
