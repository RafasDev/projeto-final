package br.com.scp.application.dto;

import br.com.scp.domain.model.ResumoMensal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumo mensal consolidado de um funcionário")
public record ResumoMensalResponse(
        Long id,
        Long fechamentoId,
        Long funcionarioId,
        Integer horasNormaisMin,
        Integer horasExtrasPagasMin,
        Integer saldoBancoHorasMin,
        Integer atrasosMin,
        Integer faltasInjustificadas,
        Integer faltasJustificadas
) {
    public static ResumoMensalResponse fromDomain(ResumoMensal r) {
        return new ResumoMensalResponse(
                r.getId(),
                r.getFechamentoId(),
                r.getFuncionarioId(),
                r.getHorasNormaisMin(),
                r.getHorasExtrasPagasMin(),
                r.getSaldoBancoHorasMin(),
                r.getAtrasosMin(),
                r.getFaltasInjustificadas(),
                r.getFaltasJustificadas()
        );
    }
}
