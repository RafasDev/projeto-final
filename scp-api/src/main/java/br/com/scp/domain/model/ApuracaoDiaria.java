package br.com.scp.domain.model;

import java.time.LocalDate;

public class ApuracaoDiaria {
    private Long id;
    private Long funcionarioId;
    private LocalDate data;
    private Integer horasTrabalhadasMin;
    private Integer atrasoMin;
    private Integer horasExtrasMin;
    private Boolean falta;
    private Boolean faltaJustificada;

    public ApuracaoDiaria() {}

    public ApuracaoDiaria(
            Long id,
            Long funcionarioId,
            LocalDate data,
            Integer horasTrabalhadasMin,
            Integer atrasoMin,
            Integer horasExtrasMin,
            Boolean falta,
            Boolean faltaJustificada) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.data = data;
        this.horasTrabalhadasMin = horasTrabalhadasMin;
        this.atrasoMin = atrasoMin;
        this.horasExtrasMin = horasExtrasMin;
        this.falta = falta;
        this.faltaJustificada = faltaJustificada;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public Integer getHorasTrabalhadasMin() { return horasTrabalhadasMin; }
    public void setHorasTrabalhadasMin(Integer horasTrabalhadasMin) { this.horasTrabalhadasMin = horasTrabalhadasMin; }

    public Integer getAtrasoMin() { return atrasoMin; }
    public void setAtrasoMin(Integer atrasoMin) { this.atrasoMin = atrasoMin; }

    public Integer getHorasExtrasMin() { return horasExtrasMin; }
    public void setHorasExtrasMin(Integer horasExtrasMin) { this.horasExtrasMin = horasExtrasMin; }

    public Boolean getFalta() { return falta; }
    public void setFalta(Boolean falta) { this.falta = falta; }

    public Boolean getFaltaJustificada() { return faltaJustificada; }
    public void setFaltaJustificada(Boolean faltaJustificada) { this.faltaJustificada = faltaJustificada; }
}
