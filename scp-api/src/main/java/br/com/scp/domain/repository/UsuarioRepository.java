package br.com.scp.domain.repository;

import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
    Usuario save(Usuario usuario);
    Optional<Usuario> findById(Long id);
    Optional<Usuario> findByLogin(String login);
    Optional<Usuario> findByFuncionarioId(Long funcionarioId);
    List<Usuario> findByPerfilAndAtivoTrue(PerfilAcesso perfil);
    List<Usuario> findAll();
    boolean existsByLogin(String login);
    boolean existsByFuncionarioId(Long funcionarioId);
}
