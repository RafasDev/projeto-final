package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.StatusFechamento;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FechamentoPonto {
    private Long id;
    private String periodo; // AAAA-MM
    private LocalDate prazo;
    private StatusFechamento status;
    private LocalDateTime fechadoEm;
    private Long rhId;

    public FechamentoPonto() {}

    public FechamentoPonto(
            Long id,
            String periodo,
            LocalDate prazo,
            StatusFechamento status,
            LocalDateTime fechadoEm,
            Long rhId) {
        this.id = id;
        this.periodo = periodo;
        this.prazo = prazo;
        this.status = status;
        this.fechadoEm = fechadoEm;
        this.rhId = rhId;
    }

    public void fechar(Long rhId, LocalDateTime agora) {
        this.status = StatusFechamento.FECHADO;
        this.rhId = rhId;
        this.fechadoEm = agora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public LocalDate getPrazo() { return prazo; }
    public void setPrazo(LocalDate prazo) { this.prazo = prazo; }

    public StatusFechamento getStatus() { return status; }
    public void setStatus(StatusFechamento status) { this.status = status; }

    public LocalDateTime getFechadoEm() { return fechadoEm; }
    public void setFechadoEm(LocalDateTime fechadoEm) { this.fechadoEm = fechadoEm; }

    public Long getRhId() { return rhId; }
    public void setRhId(Long rhId) { this.rhId = rhId; }
}
