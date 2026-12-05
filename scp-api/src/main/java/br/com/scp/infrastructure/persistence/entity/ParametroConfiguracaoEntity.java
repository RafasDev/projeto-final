package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.ParametroConfiguracao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parametros_configuracao")
public class ParametroConfiguracaoEntity {

    @Id
    @Column(length = 60)
    private String chave;

    @Column(nullable = false, length = 60)
    private String valor;

    @Column(nullable = false, length = 200)
    private String descricao;

    public static ParametroConfiguracaoEntity fromDomain(ParametroConfiguracao p) {
        ParametroConfiguracaoEntity entity = new ParametroConfiguracaoEntity();
        entity.chave = p.getChave();
        entity.valor = p.getValor();
        entity.descricao = p.getDescricao();
        return entity;
    }

    public ParametroConfiguracao toDomain() {
        return new ParametroConfiguracao(chave, valor, descricao);
    }
}
