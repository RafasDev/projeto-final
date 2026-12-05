package br.com.scp.domain.model;

import java.time.LocalDateTime;

public class RegistroAuditoria {
    private Long id;
    private Long usuarioId;
    private Long funcionarioAfetadoId;
    private LocalDateTime dataHora;
    private String entidade;
    private String campo;
    private String valorAnterior;
    private String valorNovo;
    private String justificativa;

    public RegistroAuditoria() {}

    public RegistroAuditoria(
            Long id,
            Long usuarioId,
            Long funcionarioAfetadoId,
            LocalDateTime dataHora,
            String entidade,
            String campo,
            String valorAnterior,
            String valorNovo,
            String justificativa) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.funcionarioAfetadoId = funcionarioAfetadoId;
        this.dataHora = dataHora;
        this.entidade = entidade;
        this.campo = campo;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
        this.justificativa = justificativa;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public Long getFuncionarioAfetadoId() { return funcionarioAfetadoId; }
    public void setFuncionarioAfetadoId(Long funcionarioAfetadoId) { this.funcionarioAfetadoId = funcionarioAfetadoId; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getEntidade() { return entidade; }
    public void setEntidade(String entidade) { this.entidade = entidade; }

    public String getCampo() { return campo; }
    public void setCampo(String campo) { this.campo = campo; }

    public String getValorAnterior() { return valorAnterior; }
    public void setValorAnterior(String valorAnterior) { this.valorAnterior = valorAnterior; }

    public String getValorNovo() { return valorNovo; }
    public void setValorNovo(String valorNovo) { this.valorNovo = valorNovo; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
