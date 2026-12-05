package br.com.scp.domain.repository;

import br.com.scp.domain.model.Funcionario;
import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository {
    Funcionario save(Funcionario funcionario);
    Optional<Funcionario> findById(Long id);
    List<Funcionario> findAll();
    boolean existsById(Long id);
    boolean existsByMatricula(String matricula);
    boolean existsByEmail(String email);
    boolean existsByJornadaId(Long jornadaId);
    void deleteById(Long id);
}
