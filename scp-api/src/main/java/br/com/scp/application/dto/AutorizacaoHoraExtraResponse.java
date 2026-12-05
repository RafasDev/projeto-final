package br.com.scp.application.dto;

import br.com.scp.domain.model.AutorizacaoHoraExtra;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Autorização de hora extra registrada")
public record AutorizacaoHoraExtraResponse(
        Long id,
        Long funcionarioId,
        Long gestorId,
        LocalDate data,
        Integer horasAutorizadasMin,
        LocalDateTime criadaEm
) {
    public static AutorizacaoHoraExtraResponse fromDomain(AutorizacaoHoraExtra a) {
        return new AutorizacaoHoraExtraResponse(
                a.getId(),
                a.getFuncionarioId(),
                a.getGestorId(),
                a.getData(),
                a.getHorasAutorizadasMin(),
                a.getCriadaEm()
        );
    }
}
