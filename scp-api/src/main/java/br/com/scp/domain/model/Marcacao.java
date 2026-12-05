package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.TipoMarcacao;
import java.time.LocalDateTime;

public class Marcacao {
    private Long id;
    private Long funcionarioId;
    private TipoMarcacao tipo;
    private LocalDateTime dataHora;
    private String dispositivo;
    private Boolean ajuste;
    private Long marcacaoOriginalId;

    public Marcacao() {}

    public Marcacao(
            Long id,
            Long funcionarioId,
            TipoMarcacao tipo,
            LocalDateTime dataHora,
            String dispositivo,
            Boolean ajuste,
            Long marcacaoOriginalId) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.tipo = tipo;
        this.dataHora = dataHora;
        this.dispositivo = dispositivo;
        this.ajuste = ajuste;
        this.marcacaoOriginalId = marcacaoOriginalId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public TipoMarcacao getTipo() { return tipo; }
    public void setTipo(TipoMarcacao tipo) { this.tipo = tipo; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getDispositivo() { return dispositivo; }
    public void setDispositivo(String dispositivo) { this.dispositivo = dispositivo; }

    public Boolean getAjuste() {
        return Boolean.TRUE.equals(ajuste) || marcacaoOriginalId != null;
    }
    public void setAjuste(Boolean ajuste) { this.ajuste = ajuste; }

    public Long getMarcacaoOriginalId() { return marcacaoOriginalId; }
    public void setMarcacaoOriginalId(Long marcacaoOriginalId) { this.marcacaoOriginalId = marcacaoOriginalId; }

    public String emitirComprovante(String nomeFuncionario, String matricula) {
        return "COMPROVANTE DE PONTO | Matrícula: %s | Funcionário: %s | Tipo: %s | Data/Hora: %s | Dispositivo: %s | ID: %s"
                .formatted(matricula, nomeFuncionario, tipo, dataHora, dispositivo, id);
    }
}
