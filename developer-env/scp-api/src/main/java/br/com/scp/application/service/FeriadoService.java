package br.com.scp.application.service;

import br.com.scp.application.dto.FeriadoRequest;
import br.com.scp.application.dto.FeriadoResponse;
import br.com.scp.domain.exception.DuplicateResourceException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.repository.FeriadoRepository;
import java.util.List;

public class FeriadoService {

    private final FeriadoRepository feriadoRepository;
    private final AuditoriaService auditoriaService;

    public FeriadoService(FeriadoRepository feriadoRepository, AuditoriaService auditoriaService) {
        this.feriadoRepository = feriadoRepository;
        this.auditoriaService = auditoriaService;
    }

    public FeriadoResponse criar(FeriadoRequest request, Long usuarioLogadoId) {
        if (feriadoRepository.existsByData(request.data())) {
            throw new DuplicateResourceException("Já existe feriado cadastrado para a data: " + request.data());
        }
        Feriado feriado = new Feriado(null, request.data(), request.descricao().trim());
        Feriado salvo = feriadoRepository.save(feriado);
        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "FERIADO",
                "criacao",
                null,
                salvo.getData() + " - " + salvo.getDescricao(),
                "Cadastro de feriado");
        return FeriadoResponse.fromDomain(salvo);
    }

    public List<FeriadoResponse> listar() {
        return feriadoRepository.findAll().stream()
                .map(FeriadoResponse::fromDomain)
                .toList();
    }

    public FeriadoResponse buscarPorId(Long id) {
        return FeriadoResponse.fromDomain(obterOuFalhar(id));
    }

    public FeriadoResponse atualizar(Long id, FeriadoRequest request, Long usuarioLogadoId) {
        Feriado existente = obterOuFalhar(id);
        if (!existente.getData().equals(request.data()) && feriadoRepository.existsByData(request.data())) {
            throw new DuplicateResourceException("Já existe feriado cadastrado para a data: " + request.data());
        }
        String anterior = existente.getData() + " - " + existente.getDescricao();
        existente.setData(request.data());
        existente.setDescricao(request.descricao().trim());
        Feriado salvo = feriadoRepository.save(existente);
        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "FERIADO",
                "atualizacao",
                anterior,
                salvo.getData() + " - " + salvo.getDescricao(),
                "Atualização de feriado");
        return FeriadoResponse.fromDomain(salvo);
    }

    public void excluir(Long id, Long usuarioLogadoId) {
        Feriado existente = obterOuFalhar(id);
        feriadoRepository.deleteById(id);
        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "FERIADO",
                "exclusao",
                existente.getData() + " - " + existente.getDescricao(),
                null,
                "Exclusão de feriado");
    }

    private Feriado obterOuFalhar(Long id) {
        return feriadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feriado", id));
    }
}
