package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Resultado do registro de ponto com comprovante obrigatório (RF13) e eventuais inconsistências (RF14)")
public record MarcacaoComprovanteResponse(
        MarcacaoResponse marcacao,
        String comprovante,
        List<InconsistenciaResponse> inconsistenciasDetectadas
) {}
