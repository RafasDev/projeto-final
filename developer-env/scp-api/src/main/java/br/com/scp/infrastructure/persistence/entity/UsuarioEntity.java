package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_funcionario", nullable = false, unique = true)
    private Long funcionarioId;

    @Column(nullable = false, unique = true, length = 60)
    private String login;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Column(nullable = false, length = 64)
    private String salt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private PerfilAcesso perfil;

    @Column(nullable = false)
    private Boolean ativo;

    @Column(name = "ultimo_acesso")
    private LocalDateTime ultimoAcesso;

    public static UsuarioEntity fromDomain(Usuario u) {
        UsuarioEntity entity = new UsuarioEntity();
        entity.id = u.getId();
        entity.funcionarioId = u.getFuncionarioId();
        entity.login = u.getLogin();
        entity.senhaHash = u.getSenhaHash();
        entity.salt = u.getSalt();
        entity.perfil = u.getPerfil();
        entity.ativo = u.getAtivo();
        entity.ultimoAcesso = u.getUltimoAcesso();
        return entity;
    }

    public Usuario toDomain() {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setFuncionarioId(funcionarioId);
        usuario.setLogin(login);
        usuario.setSenhaHash(senhaHash);
        usuario.setSalt(salt);
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        usuario.setUltimoAcesso(ultimoAcesso);
        return usuario;
    }
}
