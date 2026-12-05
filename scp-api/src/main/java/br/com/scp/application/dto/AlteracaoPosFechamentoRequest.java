package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Justificativa obrigatória para alteração em período fechado (RF37)")
public record AlteracaoPosFechamentoRequest(
        @NotBlank(message = "Justificativa é obrigatória para alterar período fechado")
        String justificativa
) {}
