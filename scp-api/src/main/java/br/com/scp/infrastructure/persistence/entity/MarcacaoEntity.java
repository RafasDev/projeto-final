package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "marcacoes")
public class MarcacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "funcionario_id", nullable = false)
    private Long funcionarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TipoMarcacao tipo;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = 60)
    private String dispositivo;

    @Column(nullable = false)
    private Boolean ajuste;

    @Column(name = "marcacao_original_id")
    private Long marcacaoOriginalId;

    public static MarcacaoEntity fromDomain(Marcacao m) {
        MarcacaoEntity entity = new MarcacaoEntity();
        entity.id = m.getId();
        entity.funcionarioId = m.getFuncionarioId();
        entity.tipo = m.getTipo();
        entity.dataHora = m.getDataHora();
        entity.dispositivo = m.getDispositivo();
        entity.ajuste = m.getAjuste();
        entity.marcacaoOriginalId = m.getMarcacaoOriginalId();
        return entity;
    }

    public Marcacao toDomain() {
        return new Marcacao(
                id,
                funcionarioId,
                tipo,
                dataHora,
                dispositivo,
                ajuste,
                marcacaoOriginalId
        );
    }
}
