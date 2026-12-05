package br.com.scp.application.dto;

import br.com.scp.domain.model.RegistroAuditoria;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Entrada imutável da trilha de auditoria (RF41, RF42)")
public record RegistroAuditoriaResponse(
        Long id,
        Long usuarioId,
        Long funcionarioAfetadoId,
        LocalDateTime dataHora,
        String entidade,
        String campo,
        String valorAnterior,
        String valorNovo,
        String justificativa
) {
    public static RegistroAuditoriaResponse fromDomain(RegistroAuditoria r) {
        return new RegistroAuditoriaResponse(
                r.getId(),
                r.getUsuarioId(),
                r.getFuncionarioAfetadoId(),
                r.getDataHora(),
                r.getEntidade(),
                r.getCampo(),
                r.getValorAnterior(),
                r.getValorNovo(),
                r.getJustificativa()
        );
    }
}
