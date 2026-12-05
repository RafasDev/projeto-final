package br.com.scp.application.dto;

import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.ResultadoDecisao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Decisão registrada sobre uma solicitação")
public record DecisaoResponse(
        Long id,
        Long solicitacaoId,
        Long decisorId,
        NivelDecisao nivel,
        ResultadoDecisao resultado,
        String comentario,
        LocalDateTime dataHora
) {
    public static DecisaoResponse fromDomain(Decisao d) {
        return new DecisaoResponse(
                d.getId(),
                d.getSolicitacaoId(),
                d.getDecisorId(),
                d.getNivel(),
                d.getResultado(),
                d.getComentario(),
                d.getDataHora()
        );
    }
}
