package br.com.scp.application.dto;

import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Registro de marcação de ponto")
public record MarcacaoResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long funcionarioId,
        @Schema(example = "ENTRADA") TipoMarcacao tipo,
        @Schema(example = "2026-12-02T08:00:00") LocalDateTime dataHora,
        @Schema(example = "WEB_ANGULAR") String dispositivo,
        @Schema(example = "false") Boolean ajuste,
        Long marcacaoOriginalId
) {
    public static MarcacaoResponse fromDomain(Marcacao m) {
        return new MarcacaoResponse(
                m.getId(),
                m.getFuncionarioId(),
                m.getTipo(),
                m.getDataHora(),
                m.getDispositivo(),
                m.getAjuste(),
                m.getMarcacaoOriginalId()
        );
    }
}
