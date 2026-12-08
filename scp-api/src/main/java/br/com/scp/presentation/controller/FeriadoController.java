package br.com.scp.presentation.controller;

import br.com.scp.application.dto.FeriadoRequest;
import br.com.scp.application.dto.FeriadoResponse;
import br.com.scp.application.service.FeriadoService;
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
@RequestMapping("/api/feriados")
@Tag(name = "Feriados", description = "Cadastro de feriados (UC07)")
public class FeriadoController {

    private final FeriadoService feriadoService;

    public FeriadoController(FeriadoService feriadoService) {
        this.feriadoService = feriadoService;
    }

    @PostMapping
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Cadastra um feriado")
    public ResponseEntity<FeriadoResponse> criar(@Valid @RequestBody FeriadoRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.status(HttpStatus.CREATED).body(feriadoService.criar(request, logadoId));
    }

    @GetMapping
    @Operation(summary = "Lista todos os feriados")
    public ResponseEntity<List<FeriadoResponse>> listar() {
        return ResponseEntity.ok(feriadoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca feriado por ID")
    public ResponseEntity<FeriadoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(feriadoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Atualiza um feriado")
    public ResponseEntity<FeriadoResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody FeriadoRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(feriadoService.atualizar(id, request, logadoId));
    }

    @DeleteMapping("/{id}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Exclui um feriado")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        feriadoService.excluir(id, logadoId);
        return ResponseEntity.noContent().build();
    }
}
