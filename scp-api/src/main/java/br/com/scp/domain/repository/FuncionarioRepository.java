package br.com.scp.domain.repository;

import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository {
    Funcionario save(Funcionario funcionario);
    Optional<Funcionario> findById(Long id);
    List<Funcionario> findAll();
    List<Funcionario> findByGestorId(Long gestorId);
    List<Funcionario> findByPerfilAndAtivoTrue(PerfilAcesso perfil);
    List<Funcionario> findByAtivoTrue();
    boolean existsById(Long id);
    boolean existsByMatricula(String matricula);
    boolean existsByEmail(String email);
    boolean existsByJornadaId(Long jornadaId);
}
