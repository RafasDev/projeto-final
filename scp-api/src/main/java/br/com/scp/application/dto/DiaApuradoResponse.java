package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Apuração de um dia no espelho de ponto")
public record DiaApuradoResponse(
        @Schema(example = "2026-12-01") LocalDate data,
        @Schema(example = "false") boolean feriado,
        @Schema(example = "false") boolean falta,
        @Schema(example = "false") boolean faltaJustificada,
        @Schema(example = "480") long minutosTrabalhados,
        @Schema(example = "480") long minutosPrevistos,
        @Schema(example = "0") long atrasoMinutos,
        @Schema(example = "0") long horasExtrasMinutos,
        @Schema(example = "0") long saldoMinutos,
        @Schema(example = "08:00") String horasTrabalhadasFormatado,
        List<MarcacaoResponse> marcacoes
) {}
