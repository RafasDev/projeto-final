package br.com.scp.application.dto;

import br.com.scp.domain.model.BancoHoras;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Saldo e lançamentos do banco de horas do funcionário")
public record BancoHorasResponse(
        Long funcionarioId,
        Integer saldoMin,
        String saldoFormatado,
        List<LancamentoBancoHorasResponse> lancamentos
) {
    public static BancoHorasResponse from(BancoHoras b, List<LancamentoBancoHorasResponse> lancamentos) {
        int saldo = b.getSaldoMin() != null ? b.getSaldoMin() : 0;
        String formatado = "%02d:%02d".formatted(saldo / 60, saldo % 60);
        return new BancoHorasResponse(b.getFuncionarioId(), saldo, formatado, lancamentos);
    }
}
