package br.com.scp.application.dto;

import br.com.scp.domain.model.FechamentoPonto;
import br.com.scp.domain.model.enums.StatusFechamento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Dados do fechamento mensal de ponto")
public record FechamentoPontoResponse(
        Long id,
        String periodo,
        LocalDate prazo,
        StatusFechamento status,
        LocalDateTime fechadoEm,
        Long rhId,
        List<ResumoMensalResponse> resumos,
        List<ArquivoFechamentoResponse> arquivos
) {
    public static FechamentoPontoResponse fromDomain(
            FechamentoPonto f, List<ResumoMensalResponse> resumos, List<ArquivoFechamentoResponse> arquivos) {
        return new FechamentoPontoResponse(
                f.getId(),
                f.getPeriodo(),
                f.getPrazo(),
                f.getStatus(),
                f.getFechadoEm(),
                f.getRhId(),
                resumos,
                arquivos
        );
    }
}
