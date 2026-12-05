package br.com.scp.application.dto;

import br.com.scp.domain.model.Inconsistencia;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.model.enums.TipoInconsistencia;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Inconsistência detectada na marcação ou jornada")
public record InconsistenciaResponse(
        Long id,
        Long funcionarioId,
        TipoInconsistencia tipo,
        LocalDate data,
        String descricao,
        StatusInconsistencia status,
        LocalDateTime detectadaEm
) {
    public static InconsistenciaResponse fromDomain(Inconsistencia i) {
        return new InconsistenciaResponse(
                i.getId(),
                i.getFuncionarioId(),
                i.getTipo(),
                i.getData(),
                i.getDescricao(),
                i.getStatus(),
                i.getDetectadaEm()
        );
    }
}
