package br.com.scp.application.service;

import br.com.scp.application.dto.CompensacaoRequest;
import br.com.scp.application.dto.CompensacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Compensacao;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.repository.CompensacaoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import java.util.List;

public class CompensacaoService {

    private final CompensacaoRepository compensacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final BancoHorasService bancoHorasService;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final AuditoriaService auditoriaService;

    public CompensacaoService(
            CompensacaoRepository compensacaoRepository,
            FuncionarioRepository funcionarioRepository,
            BancoHorasService bancoHorasService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService) {
        this.compensacaoRepository = compensacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.bancoHorasService = bancoHorasService;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.auditoriaService = auditoriaService;
    }

    public CompensacaoResponse registrar(CompensacaoRequest request, Long rhFuncionarioId, Long usuarioLogadoId) {
        Funcionario funcionario = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));
        if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
            throw new BusinessRuleException("Não é possível registrar compensação para funcionário inativo.");
        }

        var banco = bancoHorasService.obterOuCriar(request.funcionarioId());
        if (request.horasMin() > banco.getSaldoMin()) {
            throw new BusinessRuleException("Saldo insuficiente no banco de horas para compensação (RF33).");
        }

        Compensacao salva = compensacaoRepository.save(new Compensacao(
                null,
                request.funcionarioId(),
                rhFuncionarioId,
                request.data(),
                request.horasMin()
        ));

        bancoHorasService.debitarPorCompensacao(
                request.funcionarioId(), request.data(), request.horasMin(), salva.getId());
        apuracaoDiariaService.apurarDia(request.funcionarioId(), request.data());

        auditoriaService.registrar(
                usuarioLogadoId,
                request.funcionarioId(),
                "COMPENSACAO",
                "horas_min",
                null,
                String.valueOf(salva.getHorasMin()),
                "Compensação de banco de horas em " + request.data()
        );
        return CompensacaoResponse.fromDomain(salva);
    }

    public List<CompensacaoResponse> listarPorFuncionario(Long funcionarioId) {
        return compensacaoRepository.findByFuncionarioId(funcionarioId).stream()
                .map(CompensacaoResponse::fromDomain)
                .toList();
    }
}
