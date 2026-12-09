package br.com.scp.domain.model;

import java.time.LocalDateTime;

public class AlteracaoPosFechamento {
    private Long id;
    private Long fechamentoId;
    private Long rhId;
    private String justificativa;
    private LocalDateTime dataHora;

    public AlteracaoPosFechamento() {}

    public AlteracaoPosFechamento(
            Long id,
            Long fechamentoId,
            Long rhId,
            String justificativa,
            LocalDateTime dataHora) {
        this.id = id;
        this.fechamentoId = fechamentoId;
        this.rhId = rhId;
        this.justificativa = justificativa;
        this.dataHora = dataHora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFechamentoId() { return fechamentoId; }
    public void setFechamentoId(Long fechamentoId) { this.fechamentoId = fechamentoId; }

    public Long getRhId() { return rhId; }
    public void setRhId(Long rhId) { this.rhId = rhId; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
