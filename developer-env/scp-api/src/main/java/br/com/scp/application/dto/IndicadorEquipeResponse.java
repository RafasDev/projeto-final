package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Indicadores agregados de uma equipe em um período (UC06, RF39)")
public record IndicadorEquipeResponse(
        Long gestorId,
        String gestorNome,
        LocalDate periodoInicio,
        LocalDate periodoFim,
        int totalAtrasosMin,
        int totalFaltasInjustificadas,
        int totalFaltasJustificadas,
        int totalHorasExtrasMin,
        List<IndicadorColaboradorResponse> colaboradores
) {
    public record IndicadorColaboradorResponse(
            Long funcionarioId,
            String matricula,
            String nome,
            int atrasosMin,
            int faltasInjustificadas,
            int faltasJustificadas,
            int horasExtrasMin
    ) {}
}
