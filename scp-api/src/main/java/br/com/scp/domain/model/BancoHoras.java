package br.com.scp.domain.model;

import br.com.scp.domain.exception.BusinessRuleException;

public class BancoHoras {
    private Long funcionarioId;
    private Integer saldoMin;

    public BancoHoras() {}

    public BancoHoras(Long funcionarioId, Integer saldoMin) {
        this.funcionarioId = funcionarioId;
        this.saldoMin = saldoMin != null ? saldoMin : 0;
    }

    public void creditar(int minutos) {
        if (minutos <= 0) {
            throw new BusinessRuleException("Crédito no banco de horas deve ser positivo.");
        }
        this.saldoMin = (this.saldoMin != null ? this.saldoMin : 0) + minutos;
    }

    public void debitar(int minutos) {
        if (minutos <= 0) {
            throw new BusinessRuleException("Débito no banco de horas deve ser positivo.");
        }
        int atual = this.saldoMin != null ? this.saldoMin : 0;
        if (minutos > atual) {
            throw new BusinessRuleException("Saldo insuficiente no banco de horas para compensação.");
        }
        this.saldoMin = atual - minutos;
    }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public Integer getSaldoMin() { return saldoMin; }
    public void setSaldoMin(Integer saldoMin) { this.saldoMin = saldoMin; }
}
