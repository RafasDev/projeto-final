package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class Ajuste extends Solicitacao {
    private LocalDate dataReferencia;
    private TipoMarcacao tipoMarcacao;
    private LocalTime horarioCorreto;
    private Long marcacaoOriginalId;
    private Long marcacaoGeradaId;

    public Ajuste() {
        setTipo(TipoSolicitacao.AJUSTE);
    }

    public Ajuste(
            Long id,
            Long funcionarioId,
            LocalDateTime dataSolicitacao,
            String justificativa,
            StatusSolicitacao status,
            NivelDecisao nivelDecisao,
            LocalDate prazoGestor,
            List<Decisao> decisoes,
            LocalDate dataReferencia,
            TipoMarcacao tipoMarcacao,
            LocalTime horarioCorreto,
            Long marcacaoOriginalId,
            Long marcacaoGeradaId) {
        setId(id);
        setFuncionarioId(funcionarioId);
        setTipo(TipoSolicitacao.AJUSTE);
        setDataSolicitacao(dataSolicitacao);
        setJustificativa(justificativa);
        setStatus(status);
        setNivelDecisao(nivelDecisao);
        setPrazoGestor(prazoGestor);
        setDecisoes(decisoes);
        this.dataReferencia = dataReferencia;
        this.tipoMarcacao = tipoMarcacao;
        this.horarioCorreto = horarioCorreto;
        this.marcacaoOriginalId = marcacaoOriginalId;
        this.marcacaoGeradaId = marcacaoGeradaId;
    }

    public Marcacao gerarMarcacao() {
        return new Marcacao(
                null,
                getFuncionarioId(),
                tipoMarcacao,
                LocalDateTime.of(dataReferencia, horarioCorreto),
                "AJUSTE_APROVADO",
                Boolean.TRUE,
                marcacaoOriginalId
        );
    }

    @Override
    public LocalDate getDataReferencia() {
        return dataReferencia;
    }

    public void setDataReferencia(LocalDate dataReferencia) { this.dataReferencia = dataReferencia; }

    public TipoMarcacao getTipoMarcacao() { return tipoMarcacao; }
    public void setTipoMarcacao(TipoMarcacao tipoMarcacao) { this.tipoMarcacao = tipoMarcacao; }

    public LocalTime getHorarioCorreto() { return horarioCorreto; }
    public void setHorarioCorreto(LocalTime horarioCorreto) { this.horarioCorreto = horarioCorreto; }

    public Long getMarcacaoOriginalId() { return marcacaoOriginalId; }
    public void setMarcacaoOriginalId(Long marcacaoOriginalId) { this.marcacaoOriginalId = marcacaoOriginalId; }

    public Long getMarcacaoGeradaId() { return marcacaoGeradaId; }
    public void setMarcacaoGeradaId(Long marcacaoGeradaId) { this.marcacaoGeradaId = marcacaoGeradaId; }
}
