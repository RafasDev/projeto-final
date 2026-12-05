package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de acesso ao sistema")
public record LoginRequest(
        @Schema(description = "Login do usuário", example = "ana.souza")
        @NotBlank(message = "Login é obrigatório")
        String login,

        @Schema(description = "Senha do usuário", example = "123456")
        @NotBlank(message = "Senha é obrigatória")
        String senha
) {}
