package br.com.scp.presentation.controller;

import br.com.scp.application.dto.UsuarioRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.service.UsuarioService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequirePerfil(PerfilAcesso.RH)
@Tag(name = "Usuários", description = "Gerenciamento de credenciais de acesso (UC07 - RH)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @Operation(summary = "Cria um usuário vinculado a um funcionário")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(request, logadoId));
    }

    @GetMapping
    @Operation(summary = "Lista todos os usuários")
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca usuário por ID")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PatchMapping("/{id}/inativar")
    @Operation(summary = "Inativa usuário preservando histórico")
    public ResponseEntity<UsuarioResponse> inativar(@PathVariable Long id) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(usuarioService.inativar(id, logadoId));
    }
}
