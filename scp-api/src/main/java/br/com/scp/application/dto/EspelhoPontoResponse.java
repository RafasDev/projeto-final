package br.com.scp.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Resumo de espelho de ponto de um funcionário em um período (UC02)")
public record EspelhoPontoResponse(
        @Schema(example = "1") Long funcionarioId,
        @Schema(example = "Ana Beatriz Souza") String funcionarioNome,
        @Schema(example = "2026-12-01") LocalDate inicio,
        @Schema(example = "2026-12-02") LocalDate fim,
        @Schema(example = "960") long totalMinutosTrabalhados,
        @Schema(example = "960") long totalMinutosPrevistos,
        @Schema(example = "0") long totalAtrasoMinutos,
        @Schema(example = "0") long totalHorasExtrasMinutos,
        @Schema(example = "0") int totalFaltasInjustificadas,
        @Schema(example = "0") int totalFaltasJustificadas,
        @Schema(example = "0") int saldoBancoHorasMinutos,
        @Schema(example = "0") long saldoTotalMinutos,
        @Schema(example = "16:00") String totalTrabalhadoFormatado,
        @Schema(example = "+00:00") String saldoFormatado,
        List<DiaApuradoResponse> dias
) {}
