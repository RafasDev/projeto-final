package br.com.scp.application.dto;

import br.com.scp.domain.model.enums.PerfilAcesso;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de autenticação com token JWT")
public record LoginResponse(
        String token,
        Long usuarioId,
        Long funcionarioId,
        String login,
        String nome,
        PerfilAcesso perfil
) {}
