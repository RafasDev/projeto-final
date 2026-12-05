package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Decisão de aprovação ou rejeição de uma solicitação")
public record DecisaoSolicitacaoRequest(
        @Schema(description = "ID do funcionário decisor (gestor ou RH)", example = "2")
        @NotNull(message = "ID do decisor é obrigatório")
        Long decisorId,

        @Schema(description = "true para aprovar, false para rejeitar", example = "true")
        @NotNull(message = "Resultado da decisão é obrigatório")
        Boolean aprovada,

        @Schema(description = "Comentário sobre a decisão", example = "Ajuste conferido e aprovado.")
        String comentario
) {}
