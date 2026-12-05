package br.com.scp.infrastructure.persistence.repository;

import br.com.scp.domain.model.enums.TipoLancamento;
import br.com.scp.infrastructure.persistence.entity.LancamentoBancoHorasEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoBancoHorasJpaRepository extends JpaRepository<LancamentoBancoHorasEntity, Long> {
    List<LancamentoBancoHorasEntity> findByFuncionarioIdOrderByDataAscIdAsc(Long funcionarioId);
    List<LancamentoBancoHorasEntity> findByFuncionarioIdAndTipoAndSaldoNaoCompensadoMinGreaterThanAndPagoNoFechamentoFalseAndVencimentoGreaterThanEqualOrderByDataAscIdAsc(
            Long funcionarioId, TipoLancamento tipo, Integer minSaldo, LocalDate referencia);
    List<LancamentoBancoHorasEntity> findByTipoAndSaldoNaoCompensadoMinGreaterThanAndPagoNoFechamentoFalseAndVencimentoLessThanEqual(
            TipoLancamento tipo, Integer minSaldo, LocalDate dataLimite);
    Optional<LancamentoBancoHorasEntity> findByFuncionarioIdAndDataAndTipo(
            Long funcionarioId, LocalDate data, TipoLancamento tipo);
}
