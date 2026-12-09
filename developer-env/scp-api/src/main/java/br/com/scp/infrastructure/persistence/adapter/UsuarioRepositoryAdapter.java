package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.UsuarioRepository;
import br.com.scp.infrastructure.persistence.entity.UsuarioEntity;
import br.com.scp.infrastructure.persistence.repository.UsuarioJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario save(Usuario usuario) {
        return jpaRepository.save(UsuarioEntity.fromDomain(usuario)).toDomain();
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(UsuarioEntity::toDomain);
    }

    @Override
    public Optional<Usuario> findByLogin(String login) {
        return jpaRepository.findByLoginIgnoreCase(login).map(UsuarioEntity::toDomain);
    }

    @Override
    public Optional<Usuario> findByFuncionarioId(Long funcionarioId) {
        return jpaRepository.findByFuncionarioId(funcionarioId).map(UsuarioEntity::toDomain);
    }

    @Override
    public List<Usuario> findByPerfilAndAtivoTrue(PerfilAcesso perfil) {
        return jpaRepository.findByPerfilAndAtivoTrue(perfil).stream()
                .map(UsuarioEntity::toDomain)
                .toList();
    }

    @Override
    public List<Usuario> findAll() {
        return jpaRepository.findAll().stream().map(UsuarioEntity::toDomain).toList();
    }

    @Override
    public boolean existsByLogin(String login) {
        return jpaRepository.existsByLoginIgnoreCase(login);
    }

    @Override
    public boolean existsByFuncionarioId(Long funcionarioId) {
        return jpaRepository.existsByFuncionarioId(funcionarioId);
    }
}
