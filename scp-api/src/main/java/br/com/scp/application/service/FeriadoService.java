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

    public FeriadoService(FeriadoRepository feriadoRepository) {
        this.feriadoRepository = feriadoRepository;
    }

    public FeriadoResponse criar(FeriadoRequest request) {
        if (feriadoRepository.existsByData(request.data())) {
            throw new DuplicateResourceException("Já existe feriado cadastrado para a data: " + request.data());
        }
        Feriado feriado = new Feriado(null, request.data(), request.descricao().trim());
        return FeriadoResponse.fromDomain(feriadoRepository.save(feriado));
    }

    public List<FeriadoResponse> listar() {
        return feriadoRepository.findAll().stream()
                .map(FeriadoResponse::fromDomain)
                .toList();
    }

    public FeriadoResponse buscarPorId(Long id) {
        return FeriadoResponse.fromDomain(obterOuFalhar(id));
    }

    public FeriadoResponse atualizar(Long id, FeriadoRequest request) {
        Feriado existente = obterOuFalhar(id);
        if (!existente.getData().equals(request.data()) && feriadoRepository.existsByData(request.data())) {
            throw new DuplicateResourceException("Já existe feriado cadastrado para a data: " + request.data());
        }
        existente.setData(request.data());
        existente.setDescricao(request.descricao().trim());
        return FeriadoResponse.fromDomain(feriadoRepository.save(existente));
    }

    public void excluir(Long id) {
        if (!feriadoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Feriado", id);
        }
        feriadoRepository.deleteById(id);
    }

    private Feriado obterOuFalhar(Long id) {
        return feriadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feriado", id));
    }
}
