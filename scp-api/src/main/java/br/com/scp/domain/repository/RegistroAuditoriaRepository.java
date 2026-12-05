package br.com.scp.domain.repository;

import br.com.scp.domain.model.RegistroAuditoria;
import java.time.LocalDateTime;
import java.util.List;

public interface RegistroAuditoriaRepository {
    RegistroAuditoria save(RegistroAuditoria registro);
    List<RegistroAuditoria> findWithFilters(Long funcionarioAfetadoId, String entidade, LocalDateTime inicio, LocalDateTime fim);
}
