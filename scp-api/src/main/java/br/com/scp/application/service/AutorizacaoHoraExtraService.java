package br.com.scp.application.service;

import br.com.scp.application.dto.AutorizacaoHoraExtraRequest;
import br.com.scp.application.dto.AutorizacaoHoraExtraResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.AutorizacaoHoraExtra;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.AutorizacaoHoraExtraRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class AutorizacaoHoraExtraService {

    private final AutorizacaoHoraExtraRepository autorizacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ParametroConfiguracaoService parametroService;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public AutorizacaoHoraExtraService(
            AutorizacaoHoraExtraRepository autorizacaoRepository,
            FuncionarioRepository funcionarioRepository,
            ParametroConfiguracaoService parametroService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService,
            Clock clock) {
        this.autorizacaoRepository = autorizacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.parametroService = parametroService;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    public AutorizacaoHoraExtraResponse autorizar(
            AutorizacaoHoraExtraRequest request, Long gestorFuncionarioId, PerfilAcesso perfilLogado, Long usuarioLogadoId) {
        Funcionario funcionario = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));

        if (funcionario.getId().equals(gestorFuncionarioId)) {
            throw new BusinessRuleException("O gestor não pode autorizar hora extra para si mesmo.");
        }
        if (perfilLogado == PerfilAcesso.GESTOR
                && (funcionario.getGestorId() == null || !funcionario.getGestorId().equals(gestorFuncionarioId))) {
            throw new ForbiddenException("O gestor só pode autorizar hora extra para funcionários da sua equipe.");
        }

        int limiteMax = parametroService.obterInteiro(
                ParametroConfiguracaoService.LIMITE_HORA_EXTRA_DIA_MIN, 120);
        AutorizacaoHoraExtra autorizacao = autorizacaoRepository
                .findByFuncionarioIdAndData(request.funcionarioId(), request.data())
                .orElseGet(AutorizacaoHoraExtra::new);
        autorizacao.setFuncionarioId(request.funcionarioId());
        autorizacao.setGestorId(gestorFuncionarioId);
        autorizacao.setData(request.data());
        autorizacao.setHorasAutorizadasMin(request.horasAutorizadasMin());
        autorizacao.setCriadaEm(LocalDateTime.now(clock));

        if (!autorizacao.validar(limiteMax)) {
            throw new BusinessRuleException(
                    "Hora extra autorizada deve estar entre 1 e " + limiteMax + " minutos por dia (RN07).");
        }

        AutorizacaoHoraExtra salva = autorizacaoRepository.save(autorizacao);
        apuracaoDiariaService.apurarDia(request.funcionarioId(), request.data());

        auditoriaService.registrar(
                usuarioLogadoId,
                request.funcionarioId(),
                "AUTORIZACAO_HORA_EXTRA",
                "horas_autorizadas_min",
                null,
                String.valueOf(salva.getHorasAutorizadasMin()),
                "Autorização de hora extra para " + request.data()
        );
        return AutorizacaoHoraExtraResponse.fromDomain(salva);
    }

    public List<AutorizacaoHoraExtraResponse> listar(Long gestorId) {
        List<AutorizacaoHoraExtra> lista = (gestorId != null)
                ? autorizacaoRepository.findByGestorId(gestorId)
                : autorizacaoRepository.findAll();
        return lista.stream().map(AutorizacaoHoraExtraResponse::fromDomain).toList();
    }
}
