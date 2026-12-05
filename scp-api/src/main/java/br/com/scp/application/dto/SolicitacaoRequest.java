package br.com.scp.application.dto;

import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Dados para criação ou atualização de solicitação de ajuste ou ausência")
public record SolicitacaoRequest(
        @Schema(description = "ID do funcionário solicitante", example = "1")
        @NotNull(message = "ID do funcionário é obrigatório")
        Long funcionarioId,

        @Schema(description = "Tipo da solicitação", example = "AJUSTE")
        @NotNull(message = "Tipo da solicitação é obrigatório")
        TipoSolicitacao tipo,

        @Schema(description = "Data de referência do ajuste ou ausência", example = "2026-12-01")
        @NotNull(message = "Data de referência é obrigatória")
        LocalDate dataReferencia,

        @Schema(description = "Justificativa do pedido", example = "Esqueci de registrar a saída.")
        @NotBlank(message = "Justificativa é obrigatória")
        String justificativa,

        @Schema(description = "Tipo da marcação (obrigatório quando tipo = AJUSTE)", example = "SAIDA")
        TipoMarcacao tipoMarcacao,

        @Schema(description = "Horário correto (obrigatório quando tipo = AJUSTE)", example = "17:00:00", type = "string")
        LocalTime horarioCorreto,

        @Schema(description = "ID da marcação original (opcional para ajustes)", example = "5")
        Long marcacaoOriginalId
) {}
