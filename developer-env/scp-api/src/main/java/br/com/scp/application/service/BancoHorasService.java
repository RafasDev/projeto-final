package br.com.scp.application.service;

import br.com.scp.application.dto.BancoHorasResponse;
import br.com.scp.application.dto.LancamentoBancoHorasResponse;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BancoHorasService {

    private final BancoHorasRepository bancoHorasRepository;
    private final LancamentoBancoHorasRepository lancamentoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ParametroConfiguracaoService parametroService;

    public BancoHorasService(
            BancoHorasRepository bancoHorasRepository,
            LancamentoBancoHorasRepository lancamentoRepository,
            FuncionarioRepository funcionarioRepository,
            ParametroConfiguracaoService parametroService) {
        this.bancoHorasRepository = bancoHorasRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.parametroService = parametroService;
    }

    public BancoHoras obterOuCriar(Long funcionarioId) {
        if (!funcionarioRepository.existsById(funcionarioId)) {
            throw new ResourceNotFoundException("Funcionário", funcionarioId);
        }
        return bancoHorasRepository.findByFuncionarioId(funcionarioId)
                .orElseGet(() -> bancoHorasRepository.save(new BancoHoras(funcionarioId, 0)));
    }

    public BancoHorasResponse consultar(Long funcionarioId) {
        BancoHoras banco = obterOuCriar(funcionarioId);
        List<LancamentoBancoHorasResponse> lancamentos = lancamentoRepository.findByFuncionarioId(funcionarioId)
                .stream()
                .map(LancamentoBancoHorasResponse::fromDomain)
                .toList();
        return BancoHorasResponse.from(banco, lancamentos);
    }

    public void sincronizarCreditoDiario(Long funcionarioId, LocalDate data, int minutosExtras) {
        BancoHoras banco = obterOuCriar(funcionarioId);
        Optional<LancamentoBancoHoras> existenteOpt =
                lancamentoRepository.findCreditoByFuncionarioIdAndData(funcionarioId, data);

        int validadeMeses = parametroService.obterInteiro(
                ParametroConfiguracaoService.VALIDADE_BANCO_HORAS_MESES, 6);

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
            LancamentoBancoHoras novo = new LancamentoBancoHoras(
                    null,
                    funcionarioId,
                    data,
                    TipoLancamento.CREDITO,
                    minutosExtras,
                    data.plusMonths(validadeMeses),
                    minutosExtras,
                    Boolean.FALSE,
                    null
            );
            lancamentoRepository.save(novo);
            banco.creditar(minutosExtras);
            bancoHorasRepository.save(banco);
        }
    }

    public void debitarPorCompensacao(Long funcionarioId, LocalDate data, int minutos, Long compensacaoId) {
        BancoHoras banco = obterOuCriar(funcionarioId);
        banco.debitar(minutos);
        bancoHorasRepository.save(banco);

        int restante = minutos;
        List<LancamentoBancoHoras> creditosAbertos =
                lancamentoRepository.findCreditosAbertosParaCompensacao(funcionarioId, data);
        for (LancamentoBancoHoras credito : creditosAbertos) {
            if (restante <= 0) {
                break;
            }
            int disponivel = credito.getSaldoNaoCompensadoMin();
            int abatido = Math.min(disponivel, restante);
            credito.setSaldoNaoCompensadoMin(disponivel - abatido);
            lancamentoRepository.save(credito);
            restante -= abatido;
        }

        LancamentoBancoHoras debito = new LancamentoBancoHoras(
                null,
                funcionarioId,
                data,
                TipoLancamento.DEBITO,
                minutos,
                null,
                0,
                Boolean.FALSE,
                compensacaoId
        );
        lancamentoRepository.save(debito);
    }

    /**
     * RN08: Créditos vencidos após 6 meses sem compensação são pagos no fechamento com adicional de 50%.
     * Retorna mapa funcionarioId -> minutos extras já acrescidos do adicional.
     */
    public Map<Long, Integer> liquidarCreditosVencidos(LocalDate dataCorte) {
        int adicionalPercentual = parametroService.obterInteiro(
                ParametroConfiguracaoService.ADICIONAL_HORA_EXTRA_PERCENTUAL, 50);
        List<LancamentoBancoHoras> vencidos = lancamentoRepository.findCreditosVencidosNaoPagos(dataCorte);
        Map<Long, Integer> minutosPagosPorFuncionario = new LinkedHashMap<>();

        for (LancamentoBancoHoras credito : vencidos) {
            int saldoRestante = credito.getSaldoNaoCompensadoMin();
            if (saldoRestante <= 0) {
                continue;
            }
            credito.setPagoNoFechamento(Boolean.TRUE);
            credito.setSaldoNaoCompensadoMin(0);
            lancamentoRepository.save(credito);

            BancoHoras banco = obterOuCriar(credito.getFuncionarioId());
            banco.setSaldoMin(Math.max(0, banco.getSaldoMin() - saldoRestante));
            bancoHorasRepository.save(banco);

            int comAdicional = (int) Math.round(saldoRestante * (1.0 + adicionalPercentual / 100.0));
            minutosPagosPorFuncionario.merge(credito.getFuncionarioId(), comAdicional, Integer::sum);
        }
        return minutosPagosPorFuncionario;
    }
}
