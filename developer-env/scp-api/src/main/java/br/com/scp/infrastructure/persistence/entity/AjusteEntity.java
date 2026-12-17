package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Ajuste;
import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "ajustes")
@DiscriminatorValue("AJUSTE")
@PrimaryKeyJoinColumn(name = "id_solicitacao")
public class AjusteEntity extends SolicitacaoEntity {

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_marcacao", nullable = false, length = 25)
    private TipoMarcacao tipoMarcacao;

    @Column(name = "horario_correto", nullable = false)
    private LocalTime horarioCorreto;

    @Column(name = "marcacao_original_id")
    private Long marcacaoOriginalId;

    @Column(name = "id_marcacao_gerada", unique = true)
    private Long marcacaoGeradaId;

    public static AjusteEntity fromDomain(Ajuste a) {
        AjusteEntity entity = new AjusteEntity();
        entity.setId(a.getId());
        entity.setFuncionarioId(a.getFuncionarioId());
        entity.setStatus(a.getStatus());
        entity.setNivelDecisao(a.getNivelDecisao());
        entity.setPrazoGestor(a.getPrazoGestor());
        entity.setJustificativa(a.getJustificativa());
        entity.setDataSolicitacao(a.getDataSolicitacao());
        entity.dataReferencia = a.getDataReferencia();
        entity.tipoMarcacao = a.getTipoMarcacao();
        entity.horarioCorreto = a.getHorarioCorreto();
        entity.marcacaoOriginalId = a.getMarcacaoOriginalId();
        entity.marcacaoGeradaId = a.getMarcacaoGeradaId();
        return entity;
    }

    @Override
    public Solicitacao toDomain(List<Decisao> decisoes) {
        Ajuste ajuste = new Ajuste();
        ajuste.setId(getId());
        ajuste.setFuncionarioId(getFuncionarioId());
        ajuste.setDataSolicitacao(getDataSolicitacao());
        ajuste.setJustificativa(getJustificativa());
        ajuste.setStatus(getStatus());
        ajuste.setNivelDecisao(getNivelDecisao());
        ajuste.setPrazoGestor(getPrazoGestor());
        ajuste.setDecisoes(decisoes);
        ajuste.setDataReferencia(dataReferencia);
        ajuste.setTipoMarcacao(tipoMarcacao);
        ajuste.setHorarioCorreto(horarioCorreto);
        ajuste.setMarcacaoOriginalId(marcacaoOriginalId);
        ajuste.setMarcacaoGeradaId(marcacaoGeradaId);
        return ajuste;
    }

    public LocalDate getDataReferencia() { return dataReferencia; }
}
