package br.com.scp.application.dto;

import br.com.scp.domain.model.Ajuste;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Schema(description = "Representação de uma solicitação de ajuste ou ausência")
public record SolicitacaoResponse(
        Long id,
        Long funcionarioId,
        TipoSolicitacao tipo,
        StatusSolicitacao status,
        NivelDecisao nivelDecisao,
        LocalDate prazoGestor,
        LocalDate dataReferencia,
        String justificativa,
        TipoMarcacao tipoMarcacao,
        @Schema(type = "string") LocalTime horarioCorreto,
        Long marcacaoOriginalId,
        Long marcacaoGeradaId,
        LocalDateTime dataSolicitacao,
        List<DecisaoResponse> decisoes
) {
    public static SolicitacaoResponse fromDomain(Solicitacao s) {
        TipoMarcacao tipoMarcacao = null;
        LocalTime horarioCorreto = null;
        Long marcacaoOriginalId = null;
        Long marcacaoGeradaId = null;
        if (s instanceof Ajuste ajuste) {
            tipoMarcacao = ajuste.getTipoMarcacao();
            horarioCorreto = ajuste.getHorarioCorreto();
            marcacaoOriginalId = ajuste.getMarcacaoOriginalId();
            marcacaoGeradaId = ajuste.getMarcacaoGeradaId();
        }
        List<DecisaoResponse> decisoes = s.getDecisoes() != null
                ? s.getDecisoes().stream().map(DecisaoResponse::fromDomain).toList()
                : List.of();
        return new SolicitacaoResponse(
                s.getId(),
                s.getFuncionarioId(),
                s.getTipo(),
                s.getStatus(),
                s.getNivelDecisao(),
                s.getPrazoGestor(),
                s.getDataReferencia(),
                s.getJustificativa(),
                tipoMarcacao,
                horarioCorreto,
                marcacaoOriginalId,
                marcacaoGeradaId,
                s.getDataSolicitacao(),
                decisoes
        );
    }
}
