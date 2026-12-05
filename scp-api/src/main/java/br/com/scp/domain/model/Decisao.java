package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.ResultadoDecisao;
import java.time.LocalDateTime;

public class Decisao {
    private Long id;
    private Long solicitacaoId;
    private Long decisorId;
    private NivelDecisao nivel;
    private ResultadoDecisao resultado;
    private String comentario;
    private LocalDateTime dataHora;

    public Decisao() {}

    public Decisao(
            Long id,
            Long solicitacaoId,
            Long decisorId,
            NivelDecisao nivel,
            ResultadoDecisao resultado,
            String comentario,
            LocalDateTime dataHora) {
        this.id = id;
        this.solicitacaoId = solicitacaoId;
        this.decisorId = decisorId;
        this.nivel = nivel;
        this.resultado = resultado;
        this.comentario = comentario;
        this.dataHora = dataHora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSolicitacaoId() { return solicitacaoId; }
    public void setSolicitacaoId(Long solicitacaoId) { this.solicitacaoId = solicitacaoId; }

    public Long getDecisorId() { return decisorId; }
    public void setDecisorId(Long decisorId) { this.decisorId = decisorId; }

    public NivelDecisao getNivel() { return nivel; }
    public void setNivel(NivelDecisao nivel) { this.nivel = nivel; }

    public ResultadoDecisao getResultado() { return resultado; }
    public void setResultado(ResultadoDecisao resultado) { this.resultado = resultado; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
