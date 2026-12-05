package br.com.scp.application.dto;

import br.com.scp.domain.model.enums.PerfilAcesso;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de usuário vinculado a funcionário")
public record UsuarioRequest(
        @NotNull(message = "ID do funcionário é obrigatório")
        Long funcionarioId,

        @NotBlank(message = "Login é obrigatório")
        String login,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter ao menos 6 caracteres")
        String senha,

        @NotNull(message = "Perfil de acesso é obrigatório")
        PerfilAcesso perfil
) {}
