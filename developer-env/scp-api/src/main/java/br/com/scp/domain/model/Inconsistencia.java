package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.StatusInconsistencia;
import br.com.scp.domain.model.enums.TipoInconsistencia;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Inconsistencia {
    private Long id;
    private Long funcionarioId;
    private TipoInconsistencia tipo;
    private LocalDate data;
    private String descricao;
    private StatusInconsistencia status;
    private LocalDateTime detectadaEm;

    public Inconsistencia() {}

    public Inconsistencia(
            Long id,
            Long funcionarioId,
            TipoInconsistencia tipo,
            LocalDate data,
            String descricao,
            StatusInconsistencia status,
            LocalDateTime detectadaEm) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.tipo = tipo;
        this.data = data;
        this.descricao = descricao;
        this.status = status;
        this.detectadaEm = detectadaEm;
    }

    public void resolver() {
        this.status = StatusInconsistencia.RESOLVIDA;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public TipoInconsistencia getTipo() { return tipo; }
    public void setTipo(TipoInconsistencia tipo) { this.tipo = tipo; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public StatusInconsistencia getStatus() { return status; }
    public void setStatus(StatusInconsistencia status) { this.status = status; }

    public LocalDateTime getDetectadaEm() { return detectadaEm; }
    public void setDetectadaEm(LocalDateTime detectadaEm) { this.detectadaEm = detectadaEm; }
}
