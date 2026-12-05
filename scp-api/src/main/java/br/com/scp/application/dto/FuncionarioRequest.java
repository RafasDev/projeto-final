package br.com.scp.application.dto;

import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Dados para cadastro ou atualização de funcionário")
public record FuncionarioRequest(
        @Schema(description = "Matrícula única do funcionário", example = "MAT-001")
        @NotBlank(message = "Matrícula é obrigatória")
        String matricula,

        @Schema(description = "Nome completo", example = "Ana Beatriz Souza")
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @Schema(description = "E-mail corporativo único", example = "ana.souza@empresa.com")
        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @Schema(description = "Cargo do funcionário", example = "Desenvolvedora Backend")
        @NotBlank(message = "Cargo é obrigatório")
        String cargo,

        @Schema(description = "Perfil de acesso no sistema", example = "FUNCIONARIO")
        @NotNull(message = "Perfil de acesso é obrigatório")
        PerfilAcesso perfil,

        @Schema(description = "Forma de compensação de horas extras", example = "BANCO_DE_HORAS")
        @NotNull(message = "Forma de compensação é obrigatória")
        FormaCompensacao formaCompensacao,

        @Schema(description = "Indica se o funcionário está ativo", example = "true")
        Boolean ativo,

        @Schema(description = "ID da jornada atribuída ao funcionário", example = "1")
        @NotNull(message = "Jornada é obrigatória")
        Long jornadaId,

        @Schema(description = "ID do gestor responsável (opcional)", example = "2")
        Long gestorId
) {}
