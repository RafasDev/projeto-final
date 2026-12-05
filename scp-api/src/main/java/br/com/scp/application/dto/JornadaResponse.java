package br.com.scp.application.dto;

import br.com.scp.domain.model.Jornada;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

@Schema(description = "Representação de uma jornada de trabalho")
public record JornadaResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Comercial 8h") String nome,
        @Schema(example = "480") Integer cargaHorariaDiariaMinutos,
        @Schema(example = "08:00:00", type = "string") LocalTime horaEntrada,
        @Schema(example = "17:00:00", type = "string") LocalTime horaSaida,
        @Schema(example = "60") Integer intervaloMinutos,
        Set<DayOfWeek> diasTrabalho
) {
    public static JornadaResponse fromDomain(Jornada j) {
        return new JornadaResponse(
                j.getId(),
                j.getNome(),
                j.getCargaHorariaDiariaMinutos(),
                j.getHoraEntrada(),
                j.getHoraSaida(),
                j.getIntervaloMinutos(),
                j.getDiasTrabalho()
        );
    }
}
