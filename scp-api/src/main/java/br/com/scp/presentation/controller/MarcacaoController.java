package br.com.scp.presentation.controller;

import br.com.scp.application.dto.MarcacaoComprovanteResponse;
import br.com.scp.application.dto.MarcacaoRequest;
import br.com.scp.application.dto.MarcacaoResponse;
import br.com.scp.application.service.MarcacaoService;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marcacoes")
@Tag(name = "Marcações", description = "Registro de ponto imutável com comprovante e detecção de inconsistências (UC01)")
public class MarcacaoController {

    private final MarcacaoService marcacaoService;

    public MarcacaoController(MarcacaoService marcacaoService) {
        this.marcacaoService = marcacaoService;
    }

    @PostMapping
    @Operation(summary = "Registra marcação de ponto e emite comprovante (RF08–RF14)")
    public ResponseEntity<MarcacaoComprovanteResponse> registrar(@Valid @RequestBody MarcacaoRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        if (user.perfil() != PerfilAcesso.RH && !user.funcionarioId().equals(request.funcionarioId())) {
            throw new ForbiddenException("Você só pode registrar ponto para si mesmo.");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marcacaoService.registrar(request, user.usuarioId()));
    }

    @GetMapping
    @Operation(summary = "Lista marcações (funcionário vê apenas as próprias)")
    public ResponseEntity<List<MarcacaoResponse>> listar(@RequestParam(required = false) Long funcionarioId) {
        AuthenticatedUser user = AuthContextHolder.require();
        Long filtro = (user.perfil() == PerfilAcesso.FUNCIONARIO) ? user.funcionarioId() : funcionarioId;
        return ResponseEntity.ok(marcacaoService.listar(filtro));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca marcação por ID")
    public ResponseEntity<MarcacaoResponse> buscarPorId(@PathVariable Long id) {
        AuthenticatedUser user = AuthContextHolder.require();
        MarcacaoResponse resp = marcacaoService.buscarPorId(id);
        if (user.perfil() == PerfilAcesso.FUNCIONARIO && !user.funcionarioId().equals(resp.funcionarioId())) {
            throw new ForbiddenException("Acesso negado à marcação de outro funcionário.");
        }
        return ResponseEntity.ok(resp);
    }
}
