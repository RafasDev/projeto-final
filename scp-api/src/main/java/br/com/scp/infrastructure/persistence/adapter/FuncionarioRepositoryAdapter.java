package br.com.scp.infrastructure.persistence.adapter;

import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.infrastructure.persistence.entity.FuncionarioEntity;
import br.com.scp.infrastructure.persistence.repository.FuncionarioJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class FuncionarioRepositoryAdapter implements FuncionarioRepository {

    private final FuncionarioJpaRepository jpaRepository;

    public FuncionarioRepositoryAdapter(FuncionarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Funcionario save(Funcionario funcionario) {
        return jpaRepository.save(FuncionarioEntity.fromDomain(funcionario)).toDomain();
    }

    @Override
    public Optional<Funcionario> findById(Long id) {
        return jpaRepository.findById(id).map(FuncionarioEntity::toDomain);
    }

    @Override
    public List<Funcionario> findAll() {
        return jpaRepository.findAll().stream().map(FuncionarioEntity::toDomain).toList();
    }

    @Override
    public List<Funcionario> findByGestorId(Long gestorId) {
        return jpaRepository.findByGestorId(gestorId).stream().map(FuncionarioEntity::toDomain).toList();
    }

    @Override
    public List<Funcionario> findByPerfilAndAtivoTrue(PerfilAcesso perfil) {
        return jpaRepository.findByPerfilAndAtivoTrue(perfil).stream().map(FuncionarioEntity::toDomain).toList();
    }

    @Override
    public List<Funcionario> findByAtivoTrue() {
        return jpaRepository.findByAtivoTrue().stream().map(FuncionarioEntity::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public boolean existsByMatricula(String matricula) {
        return jpaRepository.existsByMatriculaIgnoreCase(matricula);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByJornadaId(Long jornadaId) {
        return jpaRepository.existsByJornadaId(jornadaId);
    }
}
