package br.com.scp.presentation.controller;

import br.com.scp.application.dto.LoginRequest;
import br.com.scp.application.dto.LoginResponse;
import br.com.scp.application.dto.RedefinirSenhaRequest;
import br.com.scp.application.dto.UsuarioResponse;
import br.com.scp.application.service.AuthService;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Login, usuário atual e redefinição de senha")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica usuário e retorna token JWT")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Retorna dados do usuário autenticado")
    public ResponseEntity<UsuarioResponse> me() {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(authService.obterUsuarioAtual(user.usuarioId()));
    }

    @PostMapping("/redefinir-senha/{usuarioId}")
    @Operation(summary = "Redefine a senha do usuário (próprio usuário ou RH)")
    public ResponseEntity<UsuarioResponse> redefinirSenha(
            @PathVariable Long usuarioId, @Valid @RequestBody RedefinirSenhaRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(
                authService.redefinirSenha(usuarioId, user.usuarioId(), user.perfil(), request));
    }
}
