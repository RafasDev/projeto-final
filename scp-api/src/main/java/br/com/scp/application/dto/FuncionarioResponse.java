package br.com.scp.application.dto;

import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados do funcionário")
public record FuncionarioResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "MAT-001") String matricula,
        @Schema(example = "Ana Beatriz Souza") String nome,
        @Schema(example = "ana.souza@empresa.com") String email,
        @Schema(example = "Desenvolvedora Backend") String cargo,
        @Schema(example = "FUNCIONARIO") PerfilAcesso perfil,
        @Schema(example = "BANCO_DE_HORAS") FormaCompensacao formaCompensacao,
        @Schema(example = "true") Boolean ativo,
        @Schema(example = "1") Long jornadaId,
        @Schema(example = "2") Long gestorId
) {
    public static FuncionarioResponse fromDomain(Funcionario f) {
        return new FuncionarioResponse(
                f.getId(),
                f.getMatricula(),
                f.getNome(),
                f.getEmail(),
                f.getCargo(),
                f.getPerfil(),
                f.getFormaCompensacao(),
                f.getAtivo(),
                f.getJornadaId(),
                f.getGestorId()
        );
    }
}
