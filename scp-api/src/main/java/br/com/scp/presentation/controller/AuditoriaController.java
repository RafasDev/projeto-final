package br.com.scp.presentation.controller;

import br.com.scp.application.dto.RegistroAuditoriaResponse;
import br.com.scp.application.service.AuditoriaService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auditoria")
@RequirePerfil(PerfilAcesso.RH)
@Tag(name = "Auditoria", description = "Consulta à trilha de auditoria imutável (UC10, RF41, RF42)")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    @Operation(summary = "Consulta registros de auditoria com filtros opcionais (UC10)")
    public ResponseEntity<List<RegistroAuditoriaResponse>> consultar(
            @RequestParam(required = false) Long funcionarioAfetadoId,
            @RequestParam(required = false) String entidade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(auditoriaService.consultar(funcionarioAfetadoId, entidade, inicio, fim));
    }
}
