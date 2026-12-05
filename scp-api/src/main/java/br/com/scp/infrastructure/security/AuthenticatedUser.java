package br.com.scp.infrastructure.security;

import br.com.scp.domain.model.enums.PerfilAcesso;

public record AuthenticatedUser(
        Long usuarioId,
        Long funcionarioId,
        String login,
        PerfilAcesso perfil
) {}
