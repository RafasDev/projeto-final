package br.com.scp.application.dto;

import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Dados do usuário de acesso (sem expor hash nem salt)")
public record UsuarioResponse(
        Long id,
        Long funcionarioId,
        String login,
        PerfilAcesso perfil,
        Boolean ativo,
        LocalDateTime ultimoAcesso
) {
    public static UsuarioResponse fromDomain(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getFuncionarioId(),
                u.getLogin(),
                u.getPerfil(),
                u.getAtivo(),
                u.getUltimoAcesso()
        );
    }
}
