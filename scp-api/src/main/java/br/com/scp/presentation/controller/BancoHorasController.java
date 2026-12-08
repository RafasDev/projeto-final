package br.com.scp.presentation.controller;

import br.com.scp.application.dto.BancoHorasResponse;
import br.com.scp.application.dto.CompensacaoRequest;
import br.com.scp.application.dto.CompensacaoResponse;
import br.com.scp.application.service.BancoHorasService;
import br.com.scp.application.service.CompensacaoService;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.model.enums.PerfilAcesso;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/banco-horas")
@Tag(name = "Banco de Horas", description = "Consulta de saldo e compensações pelo RH (UC02, UC07, RF32, RF33)")
public class BancoHorasController {

    private final BancoHorasService bancoHorasService;
    private final CompensacaoService compensacaoService;

    public BancoHorasController(BancoHorasService bancoHorasService, CompensacaoService compensacaoService) {
        this.bancoHorasService = bancoHorasService;
        this.compensacaoService = compensacaoService;
    }

    @GetMapping("/{funcionarioId}")
    @Operation(summary = "Consulta saldo e lançamentos do banco de horas")
    public ResponseEntity<BancoHorasResponse> consultar(@PathVariable Long funcionarioId) {
        AuthenticatedUser user = AuthContextHolder.require();
        if (user.perfil() == PerfilAcesso.FUNCIONARIO && !user.funcionarioId().equals(funcionarioId)) {
            throw new ForbiddenException("Acesso negado ao banco de horas de outro funcionário.");
        }
        return ResponseEntity.ok(bancoHorasService.consultar(funcionarioId));
    }

    @PostMapping("/compensacoes")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Registra compensação de horas até o saldo disponível (UC07, RF33)")
    public ResponseEntity<CompensacaoResponse> registrarCompensacao(
            @Valid @RequestBody CompensacaoRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(compensacaoService.registrar(request, user.funcionarioId(), user.usuarioId()));
    }

    @GetMapping("/{funcionarioId}/compensacoes")
    @Operation(summary = "Lista compensações do funcionário")
    public ResponseEntity<List<CompensacaoResponse>> listarCompensacoes(@PathVariable Long funcionarioId) {
        AuthenticatedUser user = AuthContextHolder.require();
        if (user.perfil() == PerfilAcesso.FUNCIONARIO && !user.funcionarioId().equals(funcionarioId)) {
            throw new ForbiddenException("Acesso negado às compensações de outro funcionário.");
        }
        return ResponseEntity.ok(compensacaoService.listarPorFuncionario(funcionarioId));
    }
}
