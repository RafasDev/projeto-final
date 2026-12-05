package br.com.scp.domain.model;

import java.time.LocalDateTime;

public class ArquivoFechamento {
    private Long id;
    private Long fechamentoId;
    private Integer versao;
    private LocalDateTime geradoEm;
    private String nomeArquivo;
    private String conteudoCsv;
    private Long alteracaoId;

    public ArquivoFechamento() {}

    public ArquivoFechamento(
            Long id,
            Long fechamentoId,
            Integer versao,
            LocalDateTime geradoEm,
            String nomeArquivo,
            String conteudoCsv,
            Long alteracaoId) {
        this.id = id;
        this.fechamentoId = fechamentoId;
        this.versao = versao;
        this.geradoEm = geradoEm;
        this.nomeArquivo = nomeArquivo;
        this.conteudoCsv = conteudoCsv;
        this.alteracaoId = alteracaoId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFechamentoId() { return fechamentoId; }
    public void setFechamentoId(Long fechamentoId) { this.fechamentoId = fechamentoId; }

    public Integer getVersao() { return versao; }
    public void setVersao(Integer versao) { this.versao = versao; }

    public LocalDateTime getGeradoEm() { return geradoEm; }
    public void setGeradoEm(LocalDateTime geradoEm) { this.geradoEm = geradoEm; }

    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String nomeArquivo) { this.nomeArquivo = nomeArquivo; }

    public String getConteudoCsv() { return conteudoCsv; }
    public void setConteudoCsv(String conteudoCsv) { this.conteudoCsv = conteudoCsv; }

    public Long getAlteracaoId() { return alteracaoId; }
    public void setAlteracaoId(Long alteracaoId) { this.alteracaoId = alteracaoId; }
}
