package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Comprovante emitido após registro de marcação")
public record MarcacaoComprovanteResponse(
        MarcacaoResponse marcacao,
        String comprovante
) {}