package br.com.scp.presentation.controller;

import br.com.scp.application.dto.InconsistenciaResponse;
import br.com.scp.application.service.InconsistenciaService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inconsistencias")
@Tag(name = "Inconsistências", description = "Consulta e resolução de inconsistências de ponto (RF14, RF36)")
public class InconsistenciaController {

    private final InconsistenciaService inconsistenciaService;

    public InconsistenciaController(InconsistenciaService inconsistenciaService) {
        this.inconsistenciaService = inconsistenciaService;
    }

    @GetMapping
    @Operation(summary = "Lista inconsistências (funcionário vê as próprias)")
    public ResponseEntity<List<InconsistenciaResponse>> listar(
            @RequestParam(required = false) Long funcionarioId,
            @RequestParam(required = false) StatusInconsistencia status) {
        AuthenticatedUser user = AuthContextHolder.require();
        Long filtroFunc = (user.perfil() == PerfilAcesso.FUNCIONARIO) ? user.funcionarioId() : funcionarioId;
        return ResponseEntity.ok(inconsistenciaService.listar(filtroFunc, status));
    }

    @PatchMapping("/{id}/resolver")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Marca inconsistência como resolvida (RH)")
    public ResponseEntity<InconsistenciaResponse> resolver(@PathVariable Long id) {
        return ResponseEntity.ok(inconsistenciaService.resolver(id));
    }
}
