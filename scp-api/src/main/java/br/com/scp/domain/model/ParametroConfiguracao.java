package br.com.scp.domain.model;

public class ParametroConfiguracao {
    private String chave;
    private String valor;
    private String descricao;

    public ParametroConfiguracao() {}

    public ParametroConfiguracao(String chave, String valor, String descricao) {
        this.chave = chave;
        this.valor = valor;
        this.descricao = descricao;
    }

    public int valorComoInteiro() {
        return Integer.parseInt(valor.trim());
    }

    public void alterar(String novoValor) {
        this.valor = novoValor;
    }

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
