package br.com.scp.presentation.controller;

import br.com.scp.application.dto.ParametroConfiguracaoRequest;
import br.com.scp.application.dto.ParametroConfiguracaoResponse;
import br.com.scp.application.service.ParametroConfiguracaoService;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parametros")
@Tag(name = "Parâmetros", description = "Parâmetros configuráveis das regras de ponto (RNF16)")
public class ParametroConfiguracaoController {

    private final ParametroConfiguracaoService parametroService;

    public ParametroConfiguracaoController(ParametroConfiguracaoService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping
    @Operation(summary = "Lista todos os parâmetros de configuração")
    public ResponseEntity<List<ParametroConfiguracaoResponse>> listar() {
        return ResponseEntity.ok(parametroService.listar());
    }

    @GetMapping("/{chave}")
    @Operation(summary = "Busca parâmetro por chave")
    public ResponseEntity<ParametroConfiguracaoResponse> buscarPorChave(@PathVariable String chave) {
        return ResponseEntity.ok(parametroService.buscarPorChave(chave));
    }

    @PutMapping("/{chave}")
    @RequirePerfil(PerfilAcesso.RH)
    @Operation(summary = "Atualiza valor de um parâmetro de configuração")
    public ResponseEntity<ParametroConfiguracaoResponse> alterar(
            @PathVariable String chave, @Valid @RequestBody ParametroConfiguracaoRequest request) {
        Long logadoId = AuthContextHolder.require().usuarioId();
        return ResponseEntity.ok(parametroService.alterar(chave, request, logadoId));
    }
}
