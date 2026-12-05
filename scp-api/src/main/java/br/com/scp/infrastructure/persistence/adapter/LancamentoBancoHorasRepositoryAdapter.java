package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.LancamentoBancoHoras;
import br.com.scp.domain.model.enums.TipoLancamento;
import br.com.scp.domain.repository.LancamentoBancoHorasRepository;
import br.com.scp.infrastructure.persistence.entity.LancamentoBancoHorasEntity;
import br.com.scp.infrastructure.persistence.repository.LancamentoBancoHorasJpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class LancamentoBancoHorasRepositoryAdapter implements LancamentoBancoHorasRepository {

    private final LancamentoBancoHorasJpaRepository jpaRepository;

    public LancamentoBancoHorasRepositoryAdapter(LancamentoBancoHorasJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public LancamentoBancoHoras save(LancamentoBancoHoras lancamento) {
        return jpaRepository.save(LancamentoBancoHorasEntity.fromDomain(lancamento)).toDomain();
    }

    @Override
    public List<LancamentoBancoHoras> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioIdOrderByDataAscIdAsc(funcionarioId).stream()
                .map(LancamentoBancoHorasEntity::toDomain)
                .toList();
    }

    @Override
    public List<LancamentoBancoHoras> findCreditosAbertosParaCompensacao(Long funcionarioId, LocalDate referencia) {
        return jpaRepository
                .findByFuncionarioIdAndTipoAndSaldoNaoCompensadoMinGreaterThanAndPagoNoFechamentoFalseAndVencimentoGreaterThanEqualOrderByDataAscIdAsc(
                        funcionarioId, TipoLancamento.CREDITO, 0, referencia)
                .stream()
                .map(LancamentoBancoHorasEntity::toDomain)
                .toList();
    }

    @Override
    public List<LancamentoBancoHoras> findCreditosVencidosNaoPagos(LocalDate dataLimite) {
        return jpaRepository
                .findByTipoAndSaldoNaoCompensadoMinGreaterThanAndPagoNoFechamentoFalseAndVencimentoLessThanEqual(
                        TipoLancamento.CREDITO, 0, dataLimite)
                .stream()
                .map(LancamentoBancoHorasEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<LancamentoBancoHoras> findCreditoByFuncionarioIdAndData(Long funcionarioId, LocalDate data) {
        return jpaRepository.findByFuncionarioIdAndDataAndTipo(funcionarioId, data, TipoLancamento.CREDITO)
                .map(LancamentoBancoHorasEntity::toDomain);
    }
}
