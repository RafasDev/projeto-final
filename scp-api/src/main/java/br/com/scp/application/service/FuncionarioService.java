package br.com.scp.application.service;

import br.com.scp.application.dto.FuncionarioRequest;
import br.com.scp.application.dto.FuncionarioResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.DuplicateResourceException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.BancoHoras;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.repository.BancoHorasRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.util.List;

public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final JornadaRepository jornadaRepository;
    private final BancoHorasRepository bancoHorasRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public FuncionarioService(
            FuncionarioRepository funcionarioRepository,
            JornadaRepository jornadaRepository,
            BancoHorasRepository bancoHorasRepository,
            UsuarioRepository usuarioRepository,
            AuditoriaService auditoriaService) {
        this.funcionarioRepository = funcionarioRepository;
        this.jornadaRepository = jornadaRepository;
        this.bancoHorasRepository = bancoHorasRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    public FuncionarioResponse criar(FuncionarioRequest request, Long usuarioLogadoId) {
        String matricula = request.matricula().trim();
        String email = request.email().trim().toLowerCase();

        if (funcionarioRepository.existsByMatricula(matricula)) {
            throw new DuplicateResourceException("Já existe funcionário com a matrícula: " + matricula);
        }
        if (funcionarioRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Já existe funcionário com o e-mail: " + email);
        }
        validarReferencias(request.jornadaId(), request.gestorId(), null);

        Funcionario funcionario = new Funcionario(
                null,
                matricula,
                request.nome().trim(),
                email,
                request.cargo().trim(),
                request.perfil(),
                request.formaCompensacao(),
                request.ativo() != null ? request.ativo() : Boolean.TRUE,
                request.jornadaId(),
                request.gestorId()
        );
        Funcionario salvo = funcionarioRepository.save(funcionario);
        // Composição 1-1 do DER/Diagrama de Classes: todo funcionário possui um BancoHoras.
        bancoHorasRepository.save(new BancoHoras(salvo.getId(), 0));

        auditoriaService.registrar(
                usuarioLogadoId,
                salvo.getId(),
                "FUNCIONARIO",
                "criacao",
                null,
                salvo.getMatricula() + " - " + salvo.getNome(),
                "Cadastro de funcionário"
        );
        return FuncionarioResponse.fromDomain(salvo);
    }

    public List<FuncionarioResponse> listar() {
        return funcionarioRepository.findAll().stream()
                .map(FuncionarioResponse::fromDomain)
                .toList();
    }

    public FuncionarioResponse buscarPorId(Long id) {
        return FuncionarioResponse.fromDomain(obterOuFalhar(id));
    }

    public FuncionarioResponse atualizar(Long id, FuncionarioRequest request, Long usuarioLogadoId) {
        Funcionario existente = obterOuFalhar(id);
        String matricula = request.matricula().trim();
        String email = request.email().trim().toLowerCase();

        if (!existente.getMatricula().equalsIgnoreCase(matricula)
                && funcionarioRepository.existsByMatricula(matricula)) {
            throw new DuplicateResourceException("Já existe funcionário com a matrícula: " + matricula);
        }
        if (!existente.getEmail().equalsIgnoreCase(email)
                && funcionarioRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Já existe funcionário com o e-mail: " + email);
        }
        validarReferencias(request.jornadaId(), request.gestorId(), id);

        String resumoAnterior = existente.getNome() + " | " + existente.getPerfil() + " | " + existente.getFormaCompensacao();

        existente.setMatricula(matricula);
        existente.setNome(request.nome().trim());
        existente.setEmail(email);
        existente.setCargo(request.cargo().trim());
        existente.setPerfil(request.perfil());
        existente.setFormaCompensacao(request.formaCompensacao());
        if (request.ativo() != null) {
            existente.setAtivo(request.ativo());
        }
        existente.setJornadaId(request.jornadaId());
        existente.setGestorId(request.gestorId());

        Funcionario salvo = funcionarioRepository.save(existente);

        usuarioRepository.findByFuncionarioId(salvo.getId()).ifPresent(usuario -> {
            usuario.setPerfil(salvo.getPerfil());
            if (request.ativo() != null) {
                usuario.setAtivo(request.ativo());
            }
            usuarioRepository.save(usuario);
        });

        String resumoNovo = salvo.getNome() + " | " + salvo.getPerfil() + " | " + salvo.getFormaCompensacao();
        auditoriaService.registrar(
                usuarioLogadoId,
                salvo.getId(),
                "FUNCIONARIO",
                "atualizacao",
                resumoAnterior,
                resumoNovo,
                "Atualização cadastral de funcionário"
        );
        return FuncionarioResponse.fromDomain(salvo);
    }

    public FuncionarioResponse inativar(Long id, Long usuarioLogadoId) {
        Funcionario funcionario = obterOuFalhar(id);
        funcionario.setAtivo(Boolean.FALSE);
        Funcionario salvo = funcionarioRepository.save(funcionario);

        usuarioRepository.findByFuncionarioId(id).ifPresent(usuario -> {
            usuario.inativar();
            usuarioRepository.save(usuario);
        });

        auditoriaService.registrar(
                usuarioLogadoId,
                id,
                "FUNCIONARIO",
                "ativo",
                "true",
                "false",
                "Inativação de funcionário preservando histórico"
        );
        return FuncionarioResponse.fromDomain(salvo);
    }

    private Funcionario obterOuFalhar(Long id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário", id));
    }

    private void validarReferencias(Long jornadaId, Long gestorId, Long funcionarioAtualId) {
        if (!jornadaRepository.existsById(jornadaId)) {
            throw new ResourceNotFoundException("Jornada", jornadaId);
        }
        if (gestorId != null) {
            if (gestorId.equals(funcionarioAtualId)) {
                throw new BusinessRuleException("O funcionário não pode ser gestor de si mesmo.");
            }
            if (!funcionarioRepository.existsById(gestorId)) {
                throw new ResourceNotFoundException("Gestor", gestorId);
            }
        }
    }
}
