package br.com.scp.domain.model;

import java.time.LocalDate;

public class Compensacao {
    private Long id;
    private Long funcionarioId;
    private Long rhId;
    private LocalDate data;
    private Integer horasMin;

    public Compensacao() {}

    public Compensacao(Long id, Long funcionarioId, Long rhId, LocalDate data, Integer horasMin) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.rhId = rhId;
        this.data = data;
        this.horasMin = horasMin;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public Long getRhId() { return rhId; }
    public void setRhId(Long rhId) { this.rhId = rhId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public Integer getHorasMin() { return horasMin; }
    public void setHorasMin(Integer horasMin) { this.horasMin = horasMin; }
}
