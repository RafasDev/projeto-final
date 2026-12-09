package br.com.scp.domain.model;

public class ResumoMensal {
    private Long id;
    private Long fechamentoId;
    private Long funcionarioId;
    private Integer horasNormaisMin;
    private Integer horasExtrasPagasMin;
    private Integer saldoBancoHorasMin;
    private Integer atrasosMin;
    private Integer faltasInjustificadas;
    private Integer faltasJustificadas;

    public ResumoMensal() {}

    public ResumoMensal(
            Long id,
            Long fechamentoId,
            Long funcionarioId,
            Integer horasNormaisMin,
            Integer horasExtrasPagasMin,
            Integer saldoBancoHorasMin,
            Integer atrasosMin,
            Integer faltasInjustificadas,
            Integer faltasJustificadas) {
        this.id = id;
        this.fechamentoId = fechamentoId;
        this.funcionarioId = funcionarioId;
        this.horasNormaisMin = horasNormaisMin;
        this.horasExtrasPagasMin = horasExtrasPagasMin;
        this.saldoBancoHorasMin = saldoBancoHorasMin;
        this.atrasosMin = atrasosMin;
        this.faltasInjustificadas = faltasInjustificadas;
        this.faltasJustificadas = faltasJustificadas;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFechamentoId() { return fechamentoId; }
    public void setFechamentoId(Long fechamentoId) { this.fechamentoId = fechamentoId; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public Integer getHorasNormaisMin() { return horasNormaisMin; }
    public void setHorasNormaisMin(Integer horasNormaisMin) { this.horasNormaisMin = horasNormaisMin; }

    public Integer getHorasExtrasPagasMin() { return horasExtrasPagasMin; }
    public void setHorasExtrasPagasMin(Integer horasExtrasPagasMin) { this.horasExtrasPagasMin = horasExtrasPagasMin; }

    public Integer getSaldoBancoHorasMin() { return saldoBancoHorasMin; }
    public void setSaldoBancoHorasMin(Integer saldoBancoHorasMin) { this.saldoBancoHorasMin = saldoBancoHorasMin; }

    public Integer getAtrasosMin() { return atrasosMin; }
    public void setAtrasosMin(Integer atrasosMin) { this.atrasosMin = atrasosMin; }

    public Integer getFaltasInjustificadas() { return faltasInjustificadas; }
    public void setFaltasInjustificadas(Integer faltasInjustificadas) { this.faltasInjustificadas = faltasInjustificadas; }

    public Integer getFaltasJustificadas() { return faltasJustificadas; }
    public void setFaltasJustificadas(Integer faltasJustificadas) { this.faltasJustificadas = faltasJustificadas; }
}
