package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "Dados para cadastro ou atualização de feriado")
public record FeriadoRequest(
        @Schema(description = "Data do feriado", example = "2026-12-25")
        @NotNull(message = "Data do feriado é obrigatória")
        LocalDate data,

        @Schema(description = "Descrição do feriado", example = "Natal")
        @NotBlank(message = "Descrição é obrigatória")
        String descricao
) {}
