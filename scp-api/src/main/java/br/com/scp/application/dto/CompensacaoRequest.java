package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "Registro de compensação de horas pelo RH (RF33)")
public record CompensacaoRequest(
        @NotNull(message = "ID do funcionário é obrigatório")
        Long funcionarioId,

        @NotNull(message = "Data da compensação é obrigatória")
        LocalDate data,

        @NotNull(message = "Quantidade de minutos é obrigatória")
        @Min(value = 1, message = "Minutos a compensar devem ser positivos")
        Integer horasMin
) {}
