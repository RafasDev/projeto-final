package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "lancamentos_banco_horas")
public class LancamentoBancoHorasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false)
    private Long funcionarioId;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoLancamento tipo;

    @Column(name = "horas_min", nullable = false)
    private Integer horasMin;

    private LocalDate vencimento;

    @Column(name = "saldo_nao_compensado_min", nullable = false)
    private Integer saldoNaoCompensadoMin;

    @Column(name = "pago_no_fechamento", nullable = false)
    private Boolean pagoNoFechamento;

    @Column(name = "id_compensacao", unique = true)
    private Long compensacaoId;

    public static LancamentoBancoHorasEntity fromDomain(LancamentoBancoHoras l) {
        LancamentoBancoHorasEntity entity = new LancamentoBancoHorasEntity();
        entity.id = l.getId();
        entity.funcionarioId = l.getFuncionarioId();
        entity.data = l.getData();
        entity.tipo = l.getTipo();
        entity.horasMin = l.getHorasMin();
        entity.vencimento = l.getVencimento();
        entity.saldoNaoCompensadoMin = l.getSaldoNaoCompensadoMin();
        entity.pagoNoFechamento = l.getPagoNoFechamento();
        entity.compensacaoId = l.getCompensacaoId();
        return entity;
    }

    public LancamentoBancoHoras toDomain() {
        LancamentoBancoHoras lancamento = new LancamentoBancoHoras();
        lancamento.setId(id);
        lancamento.setFuncionarioId(funcionarioId);
        lancamento.setData(data);
        lancamento.setTipo(tipo);
        lancamento.setHorasMin(horasMin);
        lancamento.setVencimento(vencimento);
        lancamento.setSaldoNaoCompensadoMin(saldoNaoCompensadoMin);
        lancamento.setPagoNoFechamento(pagoNoFechamento);
        lancamento.setCompensacaoId(compensacaoId);
        return lancamento;
    }
}
