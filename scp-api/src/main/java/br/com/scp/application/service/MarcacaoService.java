package br.com.scp.application.service;

import br.com.scp.application.dto.MarcacaoRequest;
import br.com.scp.application.dto.MarcacaoResponse;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import java.time.LocalDateTime;
import java.util.List;

public class MarcacaoService {

    private final MarcacaoRepository marcacaoRepository;
    private final FuncionarioRepository funcionarioRepository;

    public MarcacaoService(MarcacaoRepository marcacaoRepository, FuncionarioRepository funcionarioRepository) {
        this.marcacaoRepository = marcacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    public MarcacaoResponse criar(MarcacaoRequest request) {
        validarReferencias(request.funcionarioId(), request.marcacaoOriginalId());
        Marcacao marcacao = new Marcacao(
                null,
                request.funcionarioId(),
                request.tipo(),
                request.dataHora() != null ? request.dataHora() : LocalDateTime.now(),
                request.dispositivo().trim(),
                request.ajuste() != null ? request.ajuste() : Boolean.FALSE,
                request.marcacaoOriginalId()
        );
        return MarcacaoResponse.fromDomain(marcacaoRepository.save(marcacao));
    }

    public List<MarcacaoResponse> listar(Long funcionarioId) {
        List<Marcacao> resultado = (funcionarioId != null)
                ? marcacaoRepository.findByFuncionarioId(funcionarioId)
                : marcacaoRepository.findAll();
        return resultado.stream().map(MarcacaoResponse::fromDomain).toList();
    }

    public MarcacaoResponse buscarPorId(Long id) {
        return MarcacaoResponse.fromDomain(obterOuFalhar(id));
    }

    public MarcacaoResponse atualizar(Long id, MarcacaoRequest request) {
        Marcacao existente = obterOuFalhar(id);
        validarReferencias(request.funcionarioId(), request.marcacaoOriginalId());

        existente.setFuncionarioId(request.funcionarioId());
        existente.setTipo(request.tipo());
        if (request.dataHora() != null) {
            existente.setDataHora(request.dataHora());
        }
        existente.setDispositivo(request.dispositivo().trim());
        if (request.ajuste() != null) {
            existente.setAjuste(request.ajuste());
        }
        existente.setMarcacaoOriginalId(request.marcacaoOriginalId());

        return MarcacaoResponse.fromDomain(marcacaoRepository.save(existente));
    }

    public void excluir(Long id) {
        if (!marcacaoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Marcação", id);
        }
        marcacaoRepository.deleteById(id);
    }

    private Marcacao obterOuFalhar(Long id) {
        return marcacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marcação", id));
    }

    private void validarReferencias(Long funcionarioId, Long marcacaoOriginalId) {
        if (!funcionarioRepository.existsById(funcionarioId)) {
            throw new ResourceNotFoundException("Funcionário", funcionarioId);
        }
        if (marcacaoOriginalId != null && !marcacaoRepository.existsById(marcacaoOriginalId)) {
            throw new ResourceNotFoundException("Marcação original", marcacaoOriginalId);
        }
    }
}
