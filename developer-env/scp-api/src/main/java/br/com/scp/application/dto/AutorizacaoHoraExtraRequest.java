package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "Autorização prévia de hora extra pelo gestor (RN07)")
public record AutorizacaoHoraExtraRequest(
        @NotNull(message = "ID do funcionário é obrigatório")
        Long funcionarioId,

        @NotNull(message = "Data é obrigatória")
        LocalDate data,

        @NotNull(message = "Quantidade de minutos autorizados é obrigatória")
        @Min(value = 1, message = "Minutos autorizados devem ser positivos")
        Integer horasAutorizadasMin
) {}
