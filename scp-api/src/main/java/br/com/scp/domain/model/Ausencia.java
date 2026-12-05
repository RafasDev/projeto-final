package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Ausencia extends Solicitacao {
    private LocalDate dataAusencia;

    public Ausencia() {
        setTipo(TipoSolicitacao.AUSENCIA);
    }

    public Ausencia(
            Long id,
            Long funcionarioId,
            LocalDateTime dataSolicitacao,
            String justificativa,
            StatusSolicitacao status,
            LocalDate dataAusencia,
            List<Decisao> decisoes) {
        super(id, funcionarioId, TipoSolicitacao.AUSENCIA, dataSolicitacao, justificativa, status, NivelDecisao.RH, null, decisoes);
        this.dataAusencia = dataAusencia;
    }

    public boolean eJustificada() {
        return getStatus() == StatusSolicitacao.APROVADA;
    }

    @Override
    public LocalDate getDataReferencia() {
        return dataAusencia;
    }

    public LocalDate getDataAusencia() { return dataAusencia; }
    public void setDataAusencia(LocalDate dataAusencia) { this.dataAusencia = dataAusencia; }
}
