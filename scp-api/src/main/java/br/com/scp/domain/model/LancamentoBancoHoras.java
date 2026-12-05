package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.TipoLancamento;
import java.time.LocalDate;

public class LancamentoBancoHoras {
    private Long id;
    private Long funcionarioId;
    private LocalDate data;
    private TipoLancamento tipo;
    private Integer horasMin;
    private LocalDate vencimento;
    private Integer saldoNaoCompensadoMin;
    private Boolean pagoNoFechamento;
    private Long compensacaoId;

    public LancamentoBancoHoras() {}

    public LancamentoBancoHoras(
            Long id,
            Long funcionarioId,
            LocalDate data,
            TipoLancamento tipo,
            Integer horasMin,
            LocalDate vencimento,
            Integer saldoNaoCompensadoMin,
            Boolean pagoNoFechamento,
            Long compensacaoId) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.data = data;
        this.tipo = tipo;
        this.horasMin = horasMin;
        this.vencimento = vencimento;
        this.saldoNaoCompensadoMin = saldoNaoCompensadoMin;
        this.pagoNoFechamento = pagoNoFechamento;
        this.compensacaoId = compensacaoId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public TipoLancamento getTipo() { return tipo; }
    public void setTipo(TipoLancamento tipo) { this.tipo = tipo; }

    public Integer getHorasMin() { return horasMin; }
    public void setHorasMin(Integer horasMin) { this.horasMin = horasMin; }

    public LocalDate getVencimento() { return vencimento; }
    public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }

    public Integer getSaldoNaoCompensadoMin() { return saldoNaoCompensadoMin; }
    public void setSaldoNaoCompensadoMin(Integer saldoNaoCompensadoMin) { this.saldoNaoCompensadoMin = saldoNaoCompensadoMin; }

    public Boolean getPagoNoFechamento() { return pagoNoFechamento; }
    public void setPagoNoFechamento(Boolean pagoNoFechamento) { this.pagoNoFechamento = pagoNoFechamento; }

    public Long getCompensacaoId() { return compensacaoId; }
    public void setCompensacaoId(Long compensacaoId) { this.compensacaoId = compensacaoId; }
}
