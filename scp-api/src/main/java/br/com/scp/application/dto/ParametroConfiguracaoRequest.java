package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Atualização de parâmetro de configuração")
public record ParametroConfiguracaoRequest(
        @NotBlank(message = "Valor é obrigatório")
        String valor,
        String descricao
) {}
