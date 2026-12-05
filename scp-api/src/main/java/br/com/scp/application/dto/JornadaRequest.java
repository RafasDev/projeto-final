package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

@Schema(description = "Dados para criação ou atualização de jornada de trabalho")
public record JornadaRequest(
        @Schema(description = "Nome identificador da jornada", example = "Comercial 8h")
        @NotBlank(message = "Nome da jornada é obrigatório")
        String nome,

        @Schema(description = "Carga horária diária esperada em minutos", example = "480")
        @NotNull(message = "Carga horária diária é obrigatória")
        @Min(value = 60, message = "Carga horária mínima é de 60 minutos")
        @Max(value = 720, message = "Carga horária máxima é de 720 minutos")
        Integer cargaHorariaDiariaMinutos,

        @Schema(description = "Horário previsto de entrada", example = "08:00:00", type = "string")
        @NotNull(message = "Hora de entrada é obrigatória")
        LocalTime horaEntrada,

        @Schema(description = "Horário previsto de saída", example = "17:00:00", type = "string")
        @NotNull(message = "Hora de saída é obrigatória")
        LocalTime horaSaida,

        @Schema(description = "Duração prevista do intervalo em minutos", example = "60")
        @NotNull(message = "Duração do intervalo é obrigatória")
        @Min(value = 0, message = "Intervalo não pode ser negativo")
        @Max(value = 240, message = "Intervalo máximo é de 240 minutos")
        Integer intervaloMinutos,

        @Schema(description = "Dias da semana de trabalho", example = "[\"MONDAY\", \"TUESDAY\", \"WEDNESDAY\", \"THURSDAY\", \"FRIDAY\"]")
        @NotEmpty(message = "Informe ao menos um dia de trabalho")
        Set<DayOfWeek> diasTrabalho
) {}
