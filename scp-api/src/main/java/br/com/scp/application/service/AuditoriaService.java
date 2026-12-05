package br.com.scp.application.service;

import br.com.scp.application.dto.RegistroAuditoriaResponse;
import br.com.scp.domain.model.RegistroAuditoria;
import br.com.scp.domain.repository.RegistroAuditoriaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class AuditoriaService {

    private final RegistroAuditoriaRepository registroAuditoriaRepository;
    private final Clock clock;

    public AuditoriaService(RegistroAuditoriaRepository registroAuditoriaRepository, Clock clock) {
        this.registroAuditoriaRepository = registroAuditoriaRepository;
        this.clock = clock;
    }

    public RegistroAuditoria registrar(
            Long usuarioId,
            Long funcionarioAfetadoId,
            String entidade,
            String campo,
            String valorAnterior,
            String valorNovo,
            String justificativa) {
        RegistroAuditoria registro = new RegistroAuditoria(
                null,
                usuarioId,
                funcionarioAfetadoId,
                LocalDateTime.now(clock),
                entidade,
                campo,
                valorAnterior,
                valorNovo,
                justificativa
        );
        return registroAuditoriaRepository.save(registro);
    }

    public List<RegistroAuditoriaResponse> consultar(
            Long funcionarioAfetadoId, String entidade, LocalDateTime inicio, LocalDateTime fim) {
        return registroAuditoriaRepository
                .findWithFilters(funcionarioAfetadoId, entidade, inicio, fim)
                .stream()
                .map(RegistroAuditoriaResponse::fromDomain)
                .toList();
    }
}
