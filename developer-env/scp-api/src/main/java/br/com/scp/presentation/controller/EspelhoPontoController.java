package br.com.scp.presentation.controller;

import br.com.scp.application.dto.EspelhoPontoResponse;
import br.com.scp.application.service.EspelhoPontoService;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espelhos")
@Tag(name = "Espelho de Ponto", description = "Consulta de horas, saldo e espelho de ponto (UC02)")
public class EspelhoPontoController {

    private final EspelhoPontoService espelhoPontoService;

    public EspelhoPontoController(EspelhoPontoService espelhoPontoService) {
        this.espelhoPontoService = espelhoPontoService;
    }

    @GetMapping("/{funcionarioId}")
    @Operation(summary = "Gera espelho de ponto de um funcionário no período (UC02)")
    public ResponseEntity<EspelhoPontoResponse> gerar(
            @PathVariable Long funcionarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        AuthenticatedUser user = AuthContextHolder.require();
        if (user.perfil() == PerfilAcesso.FUNCIONARIO && !user.funcionarioId().equals(funcionarioId)) {
            throw new ForbiddenException("Funcionário só pode consultar o próprio espelho de ponto.");
        }
        return ResponseEntity.ok(espelhoPontoService.gerarEspelho(funcionarioId, inicio, fim));
    }
}
