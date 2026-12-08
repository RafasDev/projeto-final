package br.com.scp.presentation.controller;

import br.com.scp.application.dto.NotificacaoResponse;
import br.com.scp.application.service.NotificacaoService;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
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
@RequestMapping("/api/notificacoes")
@Tag(name = "Notificações", description = "Avisos internos do sistema (RF40)")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    @Operation(summary = "Lista as notificações do usuário autenticado")
    public ResponseEntity<List<NotificacaoResponse>> listar(@RequestParam(required = false) Boolean lida) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(notificacaoService.listarDoDestinatario(user.funcionarioId(), lida));
    }

    @PatchMapping("/{id}/lida")
    @Operation(summary = "Marca uma notificação como lida")
    public ResponseEntity<NotificacaoResponse> marcarComoLida(@PathVariable Long id) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(notificacaoService.marcarComoLida(id, user.funcionarioId()));
    }
}
