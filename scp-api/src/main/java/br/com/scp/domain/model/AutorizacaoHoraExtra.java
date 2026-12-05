package br.com.scp.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AutorizacaoHoraExtra {
    private Long id;
    private Long funcionarioId;
    private Long gestorId;
    private LocalDate data;
    private Integer horasAutorizadasMin;
    private LocalDateTime criadaEm;

    public AutorizacaoHoraExtra() {}

    public AutorizacaoHoraExtra(
            Long id,
            Long funcionarioId,
            Long gestorId,
            LocalDate data,
            Integer horasAutorizadasMin,
            LocalDateTime criadaEm) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.gestorId = gestorId;
        this.data = data;
        this.horasAutorizadasMin = horasAutorizadasMin;
        this.criadaEm = criadaEm;
    }

    public boolean validar(int limiteMaximoMin) {
        return horasAutorizadasMin != null && horasAutorizadasMin > 0 && horasAutorizadasMin <= limiteMaximoMin;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public Long getGestorId() { return gestorId; }
    public void setGestorId(Long gestorId) { this.gestorId = gestorId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public Integer getHorasAutorizadasMin() { return horasAutorizadasMin; }
    public void setHorasAutorizadasMin(Integer horasAutorizadasMin) { this.horasAutorizadasMin = horasAutorizadasMin; }

    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
}
