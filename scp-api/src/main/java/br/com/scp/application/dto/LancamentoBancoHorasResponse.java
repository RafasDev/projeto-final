package br.com.scp.application.dto;

import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Lançamento de crédito ou débito no banco de horas")
public record LancamentoBancoHorasResponse(
        Long id,
        Long funcionarioId,
        LocalDate data,
        TipoLancamento tipo,
        Integer horasMin,
        LocalDate vencimento,
        Integer saldoNaoCompensadoMin,
        Boolean pagoNoFechamento,
        Long compensacaoId
) {
    public static LancamentoBancoHorasResponse fromDomain(LancamentoBancoHoras l) {
        return new LancamentoBancoHorasResponse(
                l.getId(),
                l.getFuncionarioId(),
                l.getData(),
                l.getTipo(),
                l.getHorasMin(),
                l.getVencimento(),
                l.getSaldoNaoCompensadoMin(),
                l.getPagoNoFechamento(),
                l.getCompensacaoId()
        );
    }
}
