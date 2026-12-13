package br.com.scp.application.service;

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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class MarcacaoService {

    private final MarcacaoRepository marcacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ApuracaoDiariaService apuracaoDiariaService;
    private final Clock clock;

    public MarcacaoService(
            MarcacaoRepository marcacaoRepository,
            FuncionarioRepository funcionarioRepository,
            ApuracaoDiariaService apuracaoDiariaService,
            Clock clock) {
        this.marcacaoRepository = marcacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.apuracaoDiariaService = apuracaoDiariaService;
        this.clock = clock;
    }

    public MarcacaoComprovanteResponse registrar(MarcacaoRequest request) {
        Funcionario funcionario = funcionarioRepository.findById(request.funcionarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", request.funcionarioId()));
        if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
            throw new BusinessRuleException("Funcionário inativo não pode registrar ponto.");
        }
        if (request.marcacaoOriginalId() != null && !marcacaoRepository.existsById(request.marcacaoOriginalId())) {
            throw new ResourceNotFoundException("Marcação original", request.marcacaoOriginalId());
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate hoje = agora.toLocalDate();

        boolean jaRegistrouTipoHoje = marcacaoRepository
                .findByFuncionarioIdAndDataHoraBetween(
                        funcionario.getId(), hoje.atStartOfDay(), hoje.atTime(LocalTime.MAX))
                .stream()
                .anyMatch(m -> m.getTipo() == request.tipo());

        if (jaRegistrouTipoHoje) {
            throw new BusinessRuleException(
                    "Já existe uma marcação do tipo " + request.tipo() + " registrada hoje.");
        }

        Marcacao nova = new Marcacao(
                null,
                request.funcionarioId(),
                request.tipo(),
                agora,
                request.dispositivo().trim(),
                Boolean.FALSE,
                request.marcacaoOriginalId());
        Marcacao salva = marcacaoRepository.save(nova);

        apuracaoDiariaService.apurarDia(funcionario.getId(), hoje);

        String comprovante = salva.emitirComprovante(funcionario.getNome(), funcionario.getMatricula());
        return new MarcacaoComprovanteResponse(MarcacaoResponse.fromDomain(salva), comprovante);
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