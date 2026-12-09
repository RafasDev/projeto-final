package br.com.scp.presentation.controller;

import br.com.scp.application.dto.IndicadorEquipeResponse;
import br.com.scp.application.service.IndicadorEquipeService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indicadores")
@RequirePerfil({PerfilAcesso.GESTOR, PerfilAcesso.RH})
@Tag(name = "Indicadores", description = "Indicadores de atrasos, faltas e horas extras por equipe (UC06, RF39)")
public class IndicadorEquipeController {

    private final IndicadorEquipeService indicadorService;

    public IndicadorEquipeController(IndicadorEquipeService indicadorService) {
        this.indicadorService = indicadorService;
    }

    @GetMapping
    @Operation(summary = "Consulta indicadores de equipe (Gestor vê sua equipe; RH vê todas)")
    public ResponseEntity<List<IndicadorEquipeResponse>> consultar(
            @RequestParam(required = false) Long gestorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(
                indicadorService.consultar(gestorId, inicio, fim, user.funcionarioId(), user.perfil()));
    }
}
