package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Pendências e inconsistências que impedem o fechamento do período (RF36)")
public record PendenciasFechamentoResponse(
        String periodo,
        boolean aptoParaFechamento,
        List<InconsistenciaResponse> inconsistenciasAbertas,
        List<SolicitacaoResponse> solicitacoesPendentes
) {}
