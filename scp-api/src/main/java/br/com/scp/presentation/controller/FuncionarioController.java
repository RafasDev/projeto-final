package br.com.scp.presentation.controller;

import br.com.scp.application.dto.FuncionarioRequest;
import br.com.scp.application.dto.FuncionarioResponse;
import br.com.scp.application.service.FuncionarioService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/funcionarios")
@Tag(name = "Funcionários", description = "Cadastro e manutenção de funcionários (UC07)")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @PostMapping
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Cadastra um funcionário e inicializa seu banco de horas")
    public ResponseEntity<FuncionarioResponse> criar(@Valid @RequestBody FuncionarioRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.status(HttpStatus.CREATED).body(funcionarioService.criar(request, logadoId));
    }

    @GetMapping
    @Operation(summary = "Lista funcionários")
    public ResponseEntity<List<FuncionarioResponse>> listar() {
        return ResponseEntity.ok(funcionarioService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca funcionário por ID")
    public ResponseEntity<FuncionarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(funcionarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Atualiza os dados de um funcionário")
    public ResponseEntity<FuncionarioResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody FuncionarioRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(funcionarioService.atualizar(id, request, logadoId));
    }

    @PatchMapping("/{id}/inativar")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Inativa funcionário preservando todo o histórico de ponto")
    public ResponseEntity<FuncionarioResponse> inativar(@PathVariable Long id) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(funcionarioService.inativar(id, logadoId));
    }
}
