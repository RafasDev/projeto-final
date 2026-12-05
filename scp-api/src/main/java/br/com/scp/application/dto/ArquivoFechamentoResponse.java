package br.com.scp.application.dto;

import br.com.scp.domain.model.ArquivoFechamento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Versão do arquivo CSV gerado para a folha de pagamento (RF38)")
public record ArquivoFechamentoResponse(
        Long id,
        Long fechamentoId,
        Integer versao,
        LocalDateTime geradoEm,
        String nomeArquivo,
        Long alteracaoId
) {
    public static ArquivoFechamentoResponse fromDomain(ArquivoFechamento a) {
        return new ArquivoFechamentoResponse(
                a.getId(),
                a.getFechamentoId(),
                a.getVersao(),
                a.getGeradoEm(),
                a.getNomeArquivo(),
                a.getAlteracaoId()
        );
    }
}
