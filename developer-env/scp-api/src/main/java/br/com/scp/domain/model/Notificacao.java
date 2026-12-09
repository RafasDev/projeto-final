package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.TipoNotificacao;
import java.time.LocalDateTime;

public class Notificacao {
    private Long id;
    private Long destinatarioId;
    private TipoNotificacao tipo;
    private String mensagem;
    private LocalDateTime criadaEm;
    private Boolean lida;

    public Notificacao() {}

    public Notificacao(
            Long id,
            Long destinatarioId,
            TipoNotificacao tipo,
            String mensagem,
            LocalDateTime criadaEm,
            Boolean lida) {
        this.id = id;
        this.destinatarioId = destinatarioId;
        this.tipo = tipo;
        this.mensagem = mensagem;
        this.criadaEm = criadaEm;
        this.lida = lida;
    }

    public void marcarComoLida() {
        this.lida = Boolean.TRUE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDestinatarioId() { return destinatarioId; }
    public void setDestinatarioId(Long destinatarioId) { this.destinatarioId = destinatarioId; }

    public TipoNotificacao getTipo() { return tipo; }
    public void setTipo(TipoNotificacao tipo) { this.tipo = tipo; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }

    public Boolean getLida() { return lida; }
    public void setLida(Boolean lida) { this.lida = lida; }
}
