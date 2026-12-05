package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.ParametroConfiguracao;
import br.com.scp.domain.repository.ParametroConfiguracaoRepository;
import br.com.scp.infrastructure.persistence.entity.ParametroConfiguracaoEntity;
import br.com.scp.infrastructure.persistence.repository.ParametroConfiguracaoJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ParametroConfiguracaoRepositoryAdapter implements ParametroConfiguracaoRepository {

    private final ParametroConfiguracaoJpaRepository jpaRepository;

    public ParametroConfiguracaoRepositoryAdapter(ParametroConfiguracaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ParametroConfiguracao save(ParametroConfiguracao parametro) {
        return jpaRepository.save(ParametroConfiguracaoEntity.fromDomain(parametro)).toDomain();
    }

    @Override
    public Optional<ParametroConfiguracao> findByChave(String chave) {
        return jpaRepository.findById(chave).map(ParametroConfiguracaoEntity::toDomain);
    }

    @Override
    public List<ParametroConfiguracao> findAll() {
        return jpaRepository.findAll().stream().map(ParametroConfiguracaoEntity::toDomain).toList();
    }

    @Override
    public boolean existsByChave(String chave) {
        return jpaRepository.existsById(chave);
    }
}
