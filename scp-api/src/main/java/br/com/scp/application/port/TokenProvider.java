package br.com.scp.application.port;

import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;

public interface TokenProvider {
    String generateToken(Usuario usuario);
    TokenClaims parseAndValidate(String token);

    record TokenClaims(Long usuarioId, Long funcionarioId, String login, PerfilAcesso perfil) {}
}
