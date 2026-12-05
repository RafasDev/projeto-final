package br.com.scp.application.dto;

import br.com.scp.domain.model.Feriado;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Dados do feriado")
public record FeriadoResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "2026-12-25") LocalDate data,
        @Schema(example = "Natal") String descricao
) {
    public static FeriadoResponse fromDomain(Feriado f) {
        return new FeriadoResponse(f.getId(), f.getData(), f.getDescricao());
    }
}
