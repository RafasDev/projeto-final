package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "solicitacoes")
public class SolicitacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "funcionario_id", nullable = false)
    private Long funcionarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoSolicitacao tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSolicitacao status;

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia;

    @Column(nullable = false, length = 500)
    private String justificativa;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_marcacao", length = 25)
    private TipoMarcacao tipoMarcacao;

    @Column(name = "horario_correto")
    private LocalTime horarioCorreto;

    @Column(name = "marcacao_original_id")
    private Long marcacaoOriginalId;

    @Column(name = "data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;

    @Column(name = "decisor_id")
    private Long decisorId;

    @Column(name = "comentario_decisao", length = 500)
    private String comentarioDecisao;

    @Column(name = "data_decisao")
    private LocalDateTime dataDecisao;

    public static SolicitacaoEntity fromDomain(Solicitacao s) {
        SolicitacaoEntity entity = new SolicitacaoEntity();
        entity.id = s.getId();
        entity.funcionarioId = s.getFuncionarioId();
        entity.tipo = s.getTipo();
        entity.status = s.getStatus();
        entity.dataReferencia = s.getDataReferencia();
        entity.justificativa = s.getJustificativa();
        entity.tipoMarcacao = s.getTipoMarcacao();
        entity.horarioCorreto = s.getHorarioCorreto();
        entity.marcacaoOriginalId = s.getMarcacaoOriginalId();
        entity.dataSolicitacao = s.getDataSolicitacao();
        entity.decisorId = s.getDecisorId();
        entity.comentarioDecisao = s.getComentarioDecisao();
        entity.dataDecisao = s.getDataDecisao();
        return entity;
    }

    public Solicitacao toDomain() {
        return new Solicitacao(
                id,
                funcionarioId,
                tipo,
                status,
                dataReferencia,
                justificativa,
                tipoMarcacao,
                horarioCorreto,
                marcacaoOriginalId,
                dataSolicitacao,
                decisorId,
                comentarioDecisao,
                dataDecisao
        );
    }
}
