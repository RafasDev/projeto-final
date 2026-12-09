package br.com.scp.presentation.handler;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Modelo padronizado de resposta de erro da API")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
        @Schema(example = "2026-12-02T19:15:00") LocalDateTime timestamp,
        @Schema(example = "400") int status,
        @Schema(example = "Bad Request") String error,
        @Schema(example = "Erro de validação nos dados enviados") String message,
        @Schema(example = "/api/funcionarios") String path,
        List<FieldValidationError> fieldErrors
) {
    public record FieldValidationError(
            @Schema(example = "email") String field,
            @Schema(example = "E-mail inválido") String message
    ) {}
}
