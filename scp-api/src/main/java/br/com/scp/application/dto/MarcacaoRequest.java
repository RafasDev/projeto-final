package br.com.scp.application.dto;

import br.com.scp.domain.model.enums.TipoMarcacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "Dados para registro ou edição de marcação de ponto")
public record MarcacaoRequest(
        @Schema(description = "ID do funcionário", example = "1")
        @NotNull(message = "ID do funcionário é obrigatório")
        Long funcionarioId,

        @Schema(description = "Tipo da marcação", example = "ENTRADA")
        @NotNull(message = "Tipo da marcação é obrigatório")
        TipoMarcacao tipo,

        @Schema(description = "Data e hora da marcação (opcional na criação; padrão = agora)", example = "2026-12-02T08:00:00")
        LocalDateTime dataHora,

        @Schema(description = "Dispositivo de origem da batida", example = "WEB_ANGULAR")
        @NotBlank(message = "Dispositivo é obrigatório")
        String dispositivo,

        @Schema(description = "Indica se a marcação foi originada de um ajuste", example = "false")
        Boolean ajuste,

        @Schema(description = "ID da marcação original (quando for ajuste)", example = "10")
        Long marcacaoOriginalId
) {}
