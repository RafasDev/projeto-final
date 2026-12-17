package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BancoHorasServiceTest {

    private static final Long FUNCIONARIO_ID = 1L;

    @Mock
    private BancoHorasRepository bancoHorasRepository;
    @Mock
    private LancamentoBancoHorasRepository lancamentoRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;

    @InjectMocks
    private BancoHorasService service;

    @Test
    void deveRetornarBancoExistenteOuCriarNovoComSaldoZero() {
        BancoHoras existente = new BancoHoras(FUNCIONARIO_ID, 90);
        when(funcionarioRepository.existsById(FUNCIONARIO_ID)).thenReturn(true);
        when(bancoHorasRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(Optional.of(existente));

        assertEquals(90, service.obterOuCriar(FUNCIONARIO_ID).getSaldoMin());

        when(bancoHorasRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(Optional.empty());
        when(bancoHorasRepository.save(any(BancoHoras.class))).thenAnswer(inv -> inv.getArgument(0));

        BancoHoras criado = service.obterOuCriar(FUNCIONARIO_ID);
        assertEquals(0, criado.getSaldoMin());
        assertEquals(FUNCIONARIO_ID, criado.getFuncionarioId());
    }

    @Test
    void deveLancarNotFoundQuandoFuncionarioNaoExistir() {
        when(funcionarioRepository.existsById(FUNCIONARIO_ID)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.obterOuCriar(FUNCIONARIO_ID));
    }

    @Test
    void deveCriarLancamentoECreditarSaldoQuandoMinutosExtrasPositivos() {
        LocalDate data = LocalDate.of(2026, 12, 8);
        BancoHoras banco = new BancoHoras(FUNCIONARIO_ID, 30);
        when(funcionarioRepository.existsById(FUNCIONARIO_ID)).thenReturn(true);
        when(bancoHorasRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(Optional.of(banco));
        when(lancamentoRepository.findCreditoByFuncionarioIdAndData(FUNCIONARIO_ID, data))
                .thenReturn(Optional.empty());

        service.sincronizarCreditoDiario(FUNCIONARIO_ID, data, 120);

        ArgumentCaptor<LancamentoBancoHoras> captor = ArgumentCaptor.forClass(LancamentoBancoHoras.class);
        verify(lancamentoRepository).save(captor.capture());
        LancamentoBancoHoras salvo = captor.getValue();
        assertEquals(TipoLancamento.CREDITO, salvo.getTipo());
        assertEquals(120, salvo.getHorasMin());
        assertEquals(120, salvo.getSaldoNaoCompensadoMin());
        assertEquals(data.plusMonths(6), salvo.getVencimento());
        assertEquals(150, banco.getSaldoMin());
        verify(bancoHorasRepository).save(banco);
    }

    @Test
    void deveAtualizarLancamentoESaldoQuandoDiferencaForNaoNula() {
        LocalDate data = LocalDate.of(2026, 12, 8);
        BancoHoras banco = new BancoHoras(FUNCIONARIO_ID, 120);
        LancamentoBancoHoras existente = new LancamentoBancoHoras();
        existente.setHorasMin(100);
        existente.setSaldoNaoCompensadoMin(60);
        existente.setPagoNoFechamento(Boolean.FALSE);

        when(funcionarioRepository.existsById(FUNCIONARIO_ID)).thenReturn(true);
        when(bancoHorasRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(Optional.of(banco));
        when(lancamentoRepository.findCreditoByFuncionarioIdAndData(FUNCIONARIO_ID, data))
                .thenReturn(Optional.of(existente));

        service.sincronizarCreditoDiario(FUNCIONARIO_ID, data, 120);

        assertEquals(120, existente.getHorasMin());
        assertEquals(60, existente.getSaldoNaoCompensadoMin());
        assertEquals(140, banco.getSaldoMin());
        verify(lancamentoRepository).save(existente);
        verify(bancoHorasRepository).save(banco);
    }

    @Test
    void deveIgnorarQuandoJaPagoNoFechamentoOuSemDiferenca() {
        LocalDate data = LocalDate.of(2026, 12, 8);
        BancoHoras banco = new BancoHoras(FUNCIONARIO_ID, 100);
        LancamentoBancoHoras pago = new LancamentoBancoHoras();
        pago.setHorasMin(60);
        pago.setPagoNoFechamento(Boolean.TRUE);

        when(funcionarioRepository.existsById(FUNCIONARIO_ID)).thenReturn(true);
        when(bancoHorasRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(Optional.of(banco));
        when(lancamentoRepository.findCreditoByFuncionarioIdAndData(FUNCIONARIO_ID, data))
                .thenReturn(Optional.of(pago));

        service.sincronizarCreditoDiario(FUNCIONARIO_ID, data, 120);
        verify(lancamentoRepository, never()).save(any());

        pago.setPagoNoFechamento(Boolean.FALSE);
        service.sincronizarCreditoDiario(FUNCIONARIO_ID, data, 60);
        verify(lancamentoRepository, never()).save(any());
    }
}
