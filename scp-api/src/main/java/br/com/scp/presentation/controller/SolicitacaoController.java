package br.com.scp.presentation.controller;

import br.com.scp.application.dto.DecisaoSolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoResponse;
import br.com.scp.application.service.SolicitacaoService;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import br.com.scp.infrastructure.security.RequirePerfil;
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
@RequestMapping("/api/solicitacoes")
@Tag(name = "Solicitações", description = "Solicitação e decisão de ajustes e ausências (UC03, UC04, UC08)")
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping
    @Operation(summary = "Cria uma solicitação de ajuste ou ausência (UC03)")
    public ResponseEntity<SolicitacaoResponse> criar(@Valid @RequestBody SolicitacaoRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        if (user.perfil() != PerfilAcesso.RH && !user.funcionarioId().equals(request.funcionarioId())) {
            throw new ForbiddenException("Você só pode abrir solicitações para si mesmo.");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(solicitacaoService.criar(request, user.usuarioId()));
    }

    @GetMapping
    @Operation(summary = "Lista solicitações")
    public ResponseEntity<List<SolicitacaoResponse>> listar(
            @RequestParam(required = false) Long funcionarioId,
            @RequestParam(required = false) StatusSolicitacao status) {
        AuthenticatedUser user = AuthContextHolder.require();
        Long filtroFunc = (user.perfil() == PerfilAcesso.FUNCIONARIO) ? user.funcionarioId() : funcionarioId;
        return ResponseEntity.ok(solicitacaoService.listar(filtroFunc, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca solicitação por ID")
    public ResponseEntity<SolicitacaoResponse> buscarPorId(@PathVariable Long id) {
        AuthenticatedUser user = AuthContextHolder.require();
        SolicitacaoResponse resp = solicitacaoService.buscarPorId(id);
        if (user.perfil() == PerfilAcesso.FUNCIONARIO && !user.funcionarioId().equals(resp.funcionarioId())) {
            throw new ForbiddenException("Acesso negado à solicitação de outro funcionário.");
        }
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/{id}/decisao")
    @RequirePerfil({PerfilAcesso.GESTOR, PerfilAcesso.RH})
    @Operation(summary = "Decide solicitação no nível Gestor ou RH (UC04, UC08, RN10–RN12)")
    public ResponseEntity<SolicitacaoResponse> decidir(
            @PathVariable Long id, @Valid @RequestBody DecisaoSolicitacaoRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        Long decisorId = user.funcionarioId();
        return ResponseEntity.ok(
                solicitacaoService.decidir(id, request, decisorId, user.perfil(), user.usuarioId()));
    }

    @PostMapping("/encaminhar-vencidas")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Encaminha ao RH os ajustes com prazo do gestor vencido (RN12)")
    public ResponseEntity<List<SolicitacaoResponse>> encaminharVencidas() {
        return ResponseEntity.ok(solicitacaoService.encaminharAjustesVencidos());
    }
}
