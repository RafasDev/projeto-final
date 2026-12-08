package br.com.scp.presentation.controller;

import br.com.scp.application.dto.AlteracaoPosFechamentoRequest;
import br.com.scp.application.dto.FechamentoPontoResponse;
import br.com.scp.application.dto.PendenciasFechamentoResponse;
import br.com.scp.application.service.FechamentoPontoService;
import br.com.scp.domain.model.ArquivoFechamento;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.infrastructure.security.AuthContextHolder;
import br.com.scp.infrastructure.security.AuthenticatedUser;
import br.com.scp.infrastructure.security.RequirePerfil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fechamentos")
@RequirePerfil(PerfilAcesso.RH)
@Tag(name = "Fechamento de Ponto", description = "Fechamento mensal, arquivo CSV da folha e alteração pós-fechamento (UC09)")
public class FechamentoPontoController {

    private final FechamentoPontoService fechamentoService;

    public FechamentoPontoController(FechamentoPontoService fechamentoService) {
        this.fechamentoService = fechamentoService;
    }

    @GetMapping
    @Operation(summary = "Lista todos os fechamentos mensais")
    public ResponseEntity<List<FechamentoPontoResponse>> listar() {
        return ResponseEntity.ok(fechamentoService.listar());
    }

    @GetMapping("/{periodo}")
    @Operation(summary = "Busca fechamento do período (AAAA-MM)")
    public ResponseEntity<FechamentoPontoResponse> buscarPorPeriodo(@PathVariable String periodo) {
        return ResponseEntity.ok(fechamentoService.buscarPorPeriodo(periodo));
    }

    @GetMapping("/{periodo}/pendencias")
    @Operation(summary = "Consulta inconsistências abertas e solicitações pendentes antes do fechamento (RF36)")
    public ResponseEntity<PendenciasFechamentoResponse> consultarPendencias(@PathVariable String periodo) {
        return ResponseEntity.ok(fechamentoService.consultarPendencias(periodo));
    }

    @PostMapping("/{periodo}/fechar")
    @Operation(summary = "Fecha o período e gera o arquivo CSV da folha (UC09, RF37, RF38)")
    public ResponseEntity<FechamentoPontoResponse> fechar(@PathVariable String periodo) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(
                fechamentoService.fechar(periodo, user.funcionarioId(), user.usuarioId()));
    }

    @PostMapping("/{periodo}/alteracoes")
    @Operation(summary = "Registra alteração pós-fechamento com justificativa e gera nova versão do CSV (RF37, RF38)")
    public ResponseEntity<FechamentoPontoResponse> alterarPeriodoFechado(
            @PathVariable String periodo, @Valid @RequestBody AlteracaoPosFechamentoRequest request) {
        AuthenticatedUser user = AuthContextHolder.require();
        return ResponseEntity.ok(
                fechamentoService.alterarPeriodoFechado(
                        periodo, request.justificativa(), user.funcionarioId(), user.usuarioId()));
    }

    @GetMapping("/{periodo}/arquivo")
    @Operation(summary = "Baixa o arquivo CSV (UTF-8, separador ;) do fechamento")
    public ResponseEntity<byte[]> baixarCsv(
            @PathVariable String periodo, @RequestParam(required = false) Integer versao) {
        ArquivoFechamento arquivo = fechamentoService.obterArquivo(periodo, versao);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + arquivo.getNomeArquivo() + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(arquivo.getConteudoCsv().getBytes(StandardCharsets.UTF_8));
    }
}
