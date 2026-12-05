package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.PerfilAcesso;
import java.time.LocalDateTime;

public class Usuario {
    private Long id;
    private Long funcionarioId;
    private String login;
    private String senhaHash;
    private String salt;
    private PerfilAcesso perfil;
    private Boolean ativo;
    private LocalDateTime ultimoAcesso;

    public Usuario() {}

    public Usuario(
            Long id,
            Long funcionarioId,
            String login,
            String senhaHash,
            String salt,
            PerfilAcesso perfil,
            Boolean ativo,
            LocalDateTime ultimoAcesso) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.login = login;
        this.senhaHash = senhaHash;
        this.salt = salt;
        this.perfil = perfil;
        this.ativo = ativo;
        this.ultimoAcesso = ultimoAcesso;
    }

    public void redefinirSenha(String novaSenhaHash, String novoSalt) {
        this.senhaHash = novaSenhaHash;
        this.salt = novoSalt;
    }

    public void inativar() {
        this.ativo = Boolean.FALSE;
    }

    public void registrarAcesso(LocalDateTime agora) {
        this.ultimoAcesso = agora;
    }

    public boolean temPermissao(PerfilAcesso perfilRequerido) {
        return Boolean.TRUE.equals(this.ativo) && this.perfil == perfilRequerido;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public PerfilAcesso getPerfil() { return perfil; }
    public void setPerfil(PerfilAcesso perfil) { this.perfil = perfil; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getUltimoAcesso() { return ultimoAcesso; }
    public void setUltimoAcesso(LocalDateTime ultimoAcesso) { this.ultimoAcesso = ultimoAcesso; }
}
