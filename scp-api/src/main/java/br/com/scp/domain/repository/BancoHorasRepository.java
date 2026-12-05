package br.com.scp.domain.repository;

import br.com.scp.domain.model.BancoHoras;
import java.util.Optional;

public interface BancoHorasRepository {
    BancoHoras save(BancoHoras bancoHoras);
    Optional<BancoHoras> findByFuncionarioId(Long funcionarioId);
}
