package br.com.scp.application.dto;

import br.com.scp.domain.model.ParametroConfiguracao;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Parâmetro configurável do sistema")
public record ParametroConfiguracaoResponse(
        String chave,
        String valor,
        String descricao
) {
    public static ParametroConfiguracaoResponse fromDomain(ParametroConfiguracao p) {
        return new ParametroConfiguracaoResponse(p.getChave(), p.getValor(), p.getDescricao());
    }
}
