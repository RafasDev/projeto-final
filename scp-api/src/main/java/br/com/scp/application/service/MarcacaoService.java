package br.com.scp.application.service;

import br.com.scp.application.dto.InconsistenciaResponse;
import br.com.scp.application.dto.MarcacaoComprovanteResponse;
import br.com.scp.application.dto.MarcacaoRequest;
import br.com.scp.application.dto.MarcacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class MarcacaoService {

    private final MarcacaoRepository marcacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final InconsistenciaService inconsistenciaService;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public MarcacaoService(
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            InconsistenciaService inconsistenciaService,
            ApuracaoDiariaService apuracaoDiariaService,
            AuditoriaService auditoriaService,
            Clock clock) {
        this.marcacaoRepository = marcacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.inconsistenciaService = inconsistenciaService;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    /**
     * UC01: registra ponto usando hora do servidor (RF08), emite comprovante (RF13)
     * e sinaliza inconsistências (RF14). Marcações nunca são editadas ou apagadas (RN02/RF10).
     */
    public MarcacaoComprovanteResponse registrar(MarcacaoRequest request, Long usuarioLogadoId) {
        Funcionario funcionario = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));
        if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
            throw new BusinessRuleException("Funcionário inativo não pode registrar ponto.");
        }
        if (request.marcacaoOriginalId() != null && !marcacaoRepository.existsById(request.marcacaoOriginalId())) {
            throw new ResourceNotFoundException("Marcação original", request.marcacaoOriginalId());
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        Marcacao nova = new Marcacao(
                null,
                request.funcionarioId(),
                request.tipo(),
                agora,
                request.dispositivo().trim(),
                Boolean.FALSE,
                request.marcacaoOriginalId()
        );
        Marcacao salva = marcacaoRepository.save(nova);

        List<InconsistenciaResponse> inconsistencias =
                inconsistenciaService.detectar(funcionario.getId(), agora.toLocalDate());
        apuracaoDiariaService.apurarDia(funcionario.getId(), agora.toLocalDate());

        auditoriaService.registrar(
                usuarioLogadoId,
                funcionario.getId(),
                "MARCACAO",
                "registro",
                null,
                salva.getTipo() + " @ " + salva.getDataHora(),
                "Registro de ponto via " + salva.getDispositivo()
        );

        String comprovante = salva.emitirComprovante(funcionario.getNome(), funcionario.getMatricula());
        return new MarcacaoComprovanteResponse(MarcacaoResponse.fromDomain(salva), comprovante, inconsistencias);
    }

    public List<MarcacaoResponse> listar(Long funcionarioId) {
        List<Marcacao> resultado = (funcionarioId != null)
                ? marcacaoRepository.findByFuncionarioId(funcionarioId)
                : marcacaoRepository.findAll();
        return resultado.stream().map(MarcacaoResponse::fromDomain).toList();
    }

    public MarcacaoResponse buscarPorId(Long id) {
        Marcacao marcacao = marcacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marcação", id));
        return MarcacaoResponse.fromDomain(marcacao);
    }
}
