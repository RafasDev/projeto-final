package br.com.scp.presentation.controller;

import br.com.scp.application.dto.JornadaRequest;
import br.com.scp.application.dto.JornadaResponse;
import br.com.scp.application.service.JornadaService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jornadas")
@Tag(name = "Jornadas", description = "Cadastro de jornadas de trabalho (UC07)")
public class JornadaController {

    private final JornadaService jornadaService;

    public JornadaController(JornadaService jornadaService) {
        this.jornadaService = jornadaService;
    }

    @PostMapping
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Cria uma jornada de trabalho")
    public ResponseEntity<JornadaResponse> criar(@Valid @RequestBody JornadaRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.status(HttpStatus.CREATED).body(jornadaService.criar(request, logadoId));
    }

    @GetMapping
    @Operation(summary = "Lista todas as jornadas")
    public ResponseEntity<List<JornadaResponse>> listar() {
        return ResponseEntity.ok(jornadaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca jornada por ID")
    public ResponseEntity<JornadaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(jornadaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Atualiza uma jornada")
    public ResponseEntity<JornadaResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody JornadaRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(jornadaService.atualizar(id, request, logadoId));
    }

    @DeleteMapping("/{id}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Exclui jornada sem funcionários vinculados")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        jornadaService.excluir(id, logadoId);
        return ResponseEntity.noContent().build();
    }
}
