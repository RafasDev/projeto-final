package br.com.scp.domain.model;

import java.time.LocalDate;

public class Feriado {
    private Long id;
    private LocalDate data;
    private String descricao;

    public Feriado() {}

    public Feriado(Long id, LocalDate data, String descricao) {
        this.id = id;
        this.data = data;
        this.descricao = descricao;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
