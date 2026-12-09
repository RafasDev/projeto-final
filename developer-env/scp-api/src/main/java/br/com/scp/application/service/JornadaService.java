package br.com.scp.application.service;

import br.com.scp.application.dto.JornadaRequest;
import br.com.scp.application.dto.JornadaResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import java.util.List;

public class JornadaService {

    private final JornadaRepository jornadaRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final AuditoriaService auditoriaService;

    public JornadaService(
            JornadaRepository jornadaRepository,
            FuncionarioRepository funcionarioRepository,
            AuditoriaService auditoriaService) {
        this.jornadaRepository = jornadaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.auditoriaService = auditoriaService;
    }

    public JornadaResponse criar(JornadaRequest request, Long usuarioLogadoId) {
        validarHorarios(request);
        Jornada jornada = new Jornada(
                null,
                request.nome().trim(),
                request.cargaHorariaDiariaMinutos(),
                request.horaEntrada(),
                request.horaSaida(),
                request.intervaloMinutos(),
                request.diasTrabalho()
        );
        Jornada salva = jornadaRepository.save(jornada);
        auditoriaService.registrar(
                usuarioLogadoId, null, "JORNADA", "criacao", null, salva.getNome(), "Cadastro de jornada");
        return JornadaResponse.fromDomain(salva);
    }

    public List<JornadaResponse> listar() {
        return jornadaRepository.findAll().stream()
                .map(JornadaResponse::fromDomain)
                .toList();
    }

    public JornadaResponse buscarPorId(Long id) {
        return JornadaResponse.fromDomain(obterOuFalhar(id));
    }

    public JornadaResponse atualizar(Long id, JornadaRequest request, Long usuarioLogadoId) {
        validarHorarios(request);
        Jornada existente = obterOuFalhar(id);
        String anterior = existente.getNome();
        existente.setNome(request.nome().trim());
        existente.setCargaHorariaDiariaMinutos(request.cargaHorariaDiariaMinutos());
        existente.setHoraEntrada(request.horaEntrada());
        existente.setHoraSaida(request.horaSaida());
        existente.setIntervaloMinutos(request.intervaloMinutos());
        existente.setDiasTrabalho(request.diasTrabalho());
        Jornada salva = jornadaRepository.save(existente);
        auditoriaService.registrar(
                usuarioLogadoId, null, "JORNADA", "atualizacao", anterior, salva.getNome(), "Atualização de jornada");
        return JornadaResponse.fromDomain(salva);
    }

    public void excluir(Long id, Long usuarioLogadoId) {
        Jornada existente = obterOuFalhar(id);
        if (funcionarioRepository.existsByJornadaId(id)) {
            throw new BusinessRuleException("Não é possível excluir uma jornada vinculada a funcionários.");
        }
        jornadaRepository.deleteById(id);
        auditoriaService.registrar(
                usuarioLogadoId, null, "JORNADA", "exclusao", existente.getNome(), null, "Exclusão de jornada");
    }

    private Jornada obterOuFalhar(Long id) {
        return jornadaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jornada", id));
    }

    private void validarHorarios(JornadaRequest request) {
        if (request.horaEntrada().equals(request.horaSaida())) {
            throw new BusinessRuleException("Hora de entrada e saída não podem ser iguais.");
        }
    }
}
