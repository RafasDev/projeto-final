package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Requisição para redefinição de senha")
public record RedefinirSenhaRequest(
        @Schema(description = "Nova senha (mínimo 6 caracteres)", example = "NovaSenha123")
        @NotBlank(message = "Nova senha é obrigatória")
        @Size(min = 6, message = "Nova senha deve ter ao menos 6 caracteres")
        String novaSenha
) {}
