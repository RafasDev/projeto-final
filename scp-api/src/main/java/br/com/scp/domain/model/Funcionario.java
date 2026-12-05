package br.com.scp.domain.model;

import br.com.scp.domain.model.enums.FormaCompensacao;
import br.com.scp.domain.model.enums.PerfilAcesso;

public class Funcionario {
    private Long id;
    private String matricula;
    private String nome;
    private String email;
    private String cargo;
    private PerfilAcesso perfil;
    private FormaCompensacao formaCompensacao;
    private Boolean ativo;
    private Long jornadaId;
    private Long gestorId;

    public Funcionario() {}

    public Funcionario(
            Long id,
            String matricula,
            String nome,
            String email,
            String cargo,
            PerfilAcesso perfil,
            FormaCompensacao formaCompensacao,
            Boolean ativo,
            Long jornadaId,
            Long gestorId) {
        this.id = id;
        this.matricula = matricula;
        this.nome = nome;
        this.email = email;
        this.cargo = cargo;
        this.perfil = perfil;
        this.formaCompensacao = formaCompensacao;
        this.ativo = ativo;
        this.jornadaId = jornadaId;
        this.gestorId = gestorId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public PerfilAcesso getPerfil() { return perfil; }
    public void setPerfil(PerfilAcesso perfil) { this.perfil = perfil; }

    public FormaCompensacao getFormaCompensacao() { return formaCompensacao; }
    public void setFormaCompensacao(FormaCompensacao formaCompensacao) { this.formaCompensacao = formaCompensacao; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public Long getJornadaId() { return jornadaId; }
    public void setJornadaId(Long jornadaId) { this.jornadaId = jornadaId; }

    public Long getGestorId() { return gestorId; }
    public void setGestorId(Long gestorId) { this.gestorId = gestorId; }
}
