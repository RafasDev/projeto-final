package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "funcionarios")
public class FuncionarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String matricula;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 80)
    private String cargo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PerfilAcesso perfil;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_compensacao", nullable = false, length = 20)
    private FormaCompensacao formaCompensacao;

    @Column(nullable = false)
    private Boolean ativo;

    @Column(name = "jornada_id", nullable = false)
    private Long jornadaId;

    @Column(name = "gestor_id")
    private Long gestorId;

    public static FuncionarioEntity fromDomain(Funcionario f) {
        FuncionarioEntity entity = new FuncionarioEntity();
        entity.id = f.getId();
        entity.matricula = f.getMatricula();
        entity.nome = f.getNome();
        entity.email = f.getEmail();
        entity.cargo = f.getCargo();
        entity.perfil = f.getPerfil();
        entity.formaCompensacao = f.getFormaCompensacao();
        entity.ativo = f.getAtivo();
        entity.jornadaId = f.getJornadaId();
        entity.gestorId = f.getGestorId();
        return entity;
    }

    public Funcionario toDomain() {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(id);
        funcionario.setMatricula(matricula);
        funcionario.setNome(nome);
        funcionario.setEmail(email);
        funcionario.setCargo(cargo);
        funcionario.setPerfil(perfil);
        funcionario.setFormaCompensacao(formaCompensacao);
        funcionario.setAtivo(ativo);
        funcionario.setJornadaId(jornadaId);
        funcionario.setGestorId(gestorId);
        return funcionario;
    }
}
