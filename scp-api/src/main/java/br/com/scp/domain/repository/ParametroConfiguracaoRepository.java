package br.com.scp.domain.repository;

import br.com.scp.domain.model.ParametroConfiguracao;
import java.util.List;
import java.util.Optional;

public interface ParametroConfiguracaoRepository {
    ParametroConfiguracao save(ParametroConfiguracao parametro);
    Optional<ParametroConfiguracao> findByChave(String chave);
    List<ParametroConfiguracao> findAll();
    boolean existsByChave(String chave);
}
