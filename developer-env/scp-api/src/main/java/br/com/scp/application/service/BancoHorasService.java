package br.com.scp.application.service;

import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import java.time.LocalDate;
import java.util.Optional;

public class BancoHorasService {

    private static final int VALIDADE_BANCO_HORAS_MESES = 6;

    private final BancoHorasRepository bancoHorasRepository;
    private final LancamentoBancoHorasRepository lancamentoRepository;
    private final FuncionarioRepository funcionarioRepository;

    public BancoHorasService(
            BancoHorasRepository bancoHorasRepository,
            LancamentoBancoHorasRepository lancamentoRepository,
            FuncionarioRepository funcionarioRepository) {
        this.bancoHorasRepository = bancoHorasRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    public BancoHoras obterOuCriar(Long funcionarioId) {
        if (!funcionarioRepository.existsById(funcionarioId)) {
            throw new ResourceNotFoundException("Funcionário", funcionarioId);
        }
        return bancoHorasRepository.findByFuncionarioId(funcionarioId)
                .orElseGet(() -> bancoHorasRepository.save(new BancoHoras(funcionarioId, 0)));
    }

    public void sincronizarCreditoDiario(Long funcionarioId, LocalDate data, int minutosExtras) {
        BancoHoras banco = obterOuCriar(funcionarioId);
        Optional<LancamentoBancoHoras> existenteOpt =
                lancamentoRepository.findCreditoByFuncionarioIdAndData(funcionarioId, data);

        if (existenteOpt.isPresent()) {
            LancamentoBancoHoras existente = existenteOpt.get();
            if (Boolean.TRUE.equals(existente.getPagoNoFechamento())) {
                return;
            }
            int diferenca = minutosExtras - existente.getHorasMin();
            if (diferenca == 0) {
                return;
            }
            existente.setHorasMin(Math.max(0, minutosExtras));
            int jaCompensado = Math.max(0, existente.getHorasMin() - existente.getSaldoNaoCompensadoMin());
            existente.setSaldoNaoCompensadoMin(Math.max(0, minutosExtras - jaCompensado));
            lancamentoRepository.save(existente);

            banco.setSaldoMin(Math.max(0, banco.getSaldoMin() + diferenca));
            bancoHorasRepository.save(banco);
        } else if (minutosExtras > 0) {
            LancamentoBancoHoras novo = new LancamentoBancoHoras();
            novo.setFuncionarioId(funcionarioId);
            novo.setData(data);
            novo.setTipo(TipoLancamento.CREDITO);
            novo.setHorasMin(minutosExtras);
            novo.setVencimento(data.plusMonths(VALIDADE_BANCO_HORAS_MESES));
            novo.setSaldoNaoCompensadoMin(minutosExtras);
            novo.setPagoNoFechamento(Boolean.FALSE);
            lancamentoRepository.save(novo);
            banco.creditar(minutosExtras);
            bancoHorasRepository.save(banco);
        }
    }
}