package br.com.scp.application.dto;

import br.com.scp.domain.model.AlteracaoPosFechamento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Registro de alteração pós-fechamento")
public record AlteracaoPosFechamentoResponse(
        Long id,
        Long fechamentoId,
        Long rhId,
        String justificativa,
        LocalDateTime dataHora
) {
    public static AlteracaoPosFechamentoResponse fromDomain(AlteracaoPosFechamento a) {
        return new AlteracaoPosFechamentoResponse(
                a.getId(), a.getFechamentoId(), a.getRhId(), a.getJustificativa(), a.getDataHora());
    }
}
