package br.com.scp.application.dto;

import br.com.scp.domain.model.Compensacao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Compensação de horas registrada")
public record CompensacaoResponse(
        Long id,
        Long funcionarioId,
        Long rhId,
        LocalDate data,
        Integer horasMin
) {
    public static CompensacaoResponse fromDomain(Compensacao c) {
        return new CompensacaoResponse(c.getId(), c.getFuncionarioId(), c.getRhId(), c.getData(), c.getHorasMin());
    }
}
