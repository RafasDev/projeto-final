package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.ArquivoFechamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "arquivos_fechamento",
        uniqueConstraints = @UniqueConstraint(name = "uk_arquivo_fech_versao", columnNames = {"id_fechamento", "versao"})
)
public class ArquivoFechamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_fechamento", nullable = false)
    private Long fechamentoId;

    @Column(nullable = false)
    private Integer versao;

    @Column(name = "gerado_em", nullable = false)
    private LocalDateTime geradoEm;

    @Column(name = "nome_arquivo", nullable = false, length = 120)
    private String nomeArquivo;

    @Column(name = "conteudo_csv", nullable = false, columnDefinition = "TEXT")
    private String conteudoCsv;

    @Column(name = "id_alteracao", unique = true)
    private Long alteracaoId;

    public static ArquivoFechamentoEntity fromDomain(ArquivoFechamento a) {
        ArquivoFechamentoEntity entity = new ArquivoFechamentoEntity();
        entity.id = a.getId();
        entity.fechamentoId = a.getFechamentoId();
        entity.versao = a.getVersao();
        entity.geradoEm = a.getGeradoEm();
        entity.nomeArquivo = a.getNomeArquivo();
        entity.conteudoCsv = a.getConteudoCsv();
        entity.alteracaoId = a.getAlteracaoId();
        return entity;
    }

    public ArquivoFechamento toDomain() {
        return new ArquivoFechamento(id, fechamentoId, versao, geradoEm, nomeArquivo, conteudoCsv, alteracaoId);
    }
}
