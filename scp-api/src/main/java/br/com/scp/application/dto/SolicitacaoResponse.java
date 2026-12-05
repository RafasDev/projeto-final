package br.com.scp.application.dto;

import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Representação de uma solicitação de ajuste ou ausência")
public record SolicitacaoResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long funcionarioId,
        @Schema(example = "AJUSTE") TipoSolicitacao tipo,
        @Schema(example = "PENDENTE") StatusSolicitacao status,
        @Schema(example = "2026-12-01") LocalDate dataReferencia,
        @Schema(example = "Esqueci de registrar a saída.") String justificativa,
        @Schema(example = "SAIDA") TipoMarcacao tipoMarcacao,
        @Schema(example = "17:00:00", type = "string") LocalTime horarioCorreto,
        Long marcacaoOriginalId,
        LocalDateTime dataSolicitacao,
        Long decisorId,
        String comentarioDecisao,
        LocalDateTime dataDecisao
) {
    public static SolicitacaoResponse fromDomain(Solicitacao s) {
        return new SolicitacaoResponse(
                s.getId(),
                s.getFuncionarioId(),
                s.getTipo(),
                s.getStatus(),
                s.getDataReferencia(),
                s.getJustificativa(),
                s.getTipoMarcacao(),
                s.getHorarioCorreto(),
                s.getMarcacaoOriginalId(),
                s.getDataSolicitacao(),
                s.getDecisorId(),
                s.getComentarioDecisao(),
                s.getDataDecisao()
        );
    }
}
