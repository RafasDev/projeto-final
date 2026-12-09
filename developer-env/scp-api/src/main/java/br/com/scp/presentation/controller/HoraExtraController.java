package br.com.scp.presentation.controller;

import br.com.scp.application.dto.AutorizacaoHoraExtraRequest;
import br.com.scp.application.dto.AutorizacaoHoraExtraResponse;
import br.com.scp.application.service.AutorizacaoHoraExtraService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/horas-extras")
@RequirePerfil({PerfilAcesso.GESTOR, PerfilAcesso.RH})
@Tag(name = "Horas Extras", description = "Autorização prévia de hora extra pelo gestor (UC05, RN07)")
public class HoraExtraController {

    private final AutorizacaoHoraExtraService autorizacaoService;

    public HoraExtraController(AutorizacaoHoraExtraService autorizacaoService) {
        this.autorizacaoService = autorizacaoService;
    }

    @PostMapping
    @Operation(summary = "Autoriza hora extra prévia para funcionário até o limite diário (UC05)")
    public ResponseEntity<AutorizacaoHoraExtraResponse> autorizar(
            @Valid @RequestBody AutorizacaoHoraExtraRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(autorizacaoService.autorizar(
                        request, user.funcionarioId(), user.perfil(), user.usuarioId()));
    }

    @GetMapping
    @Operation(summary = "Lista autorizações de hora extra")
    public ResponseEntity<List<AutorizacaoHoraExtraResponse>> listar(
            @RequestParam(required = false) Long gestorId) {
        AuthenticatedUser user = AuthContextHolder.require();
        Long filtro = (user.perfil() == PerfilAcesso.GESTOR) ? user.funcionarioId() : gestorId;
        return ResponseEntity.ok(autorizacaoService.listar(filtro));
    }
}
