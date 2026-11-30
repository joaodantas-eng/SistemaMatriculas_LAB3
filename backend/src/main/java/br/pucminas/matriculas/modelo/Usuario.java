package br.pucminas.matriculas.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.security.crypto.password.PasswordEncoder;

public abstract class Usuario {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String login;

    private String senha;

    protected Usuario() {
    }

    protected Usuario(String nome, String login) {
        this.nome = nome;
        this.login = login;
    }

    public abstract Perfil getPerfil();

    public void definirSenha(String senhaAberta, PasswordEncoder codificador) {
        this.senha = codificador.encode(senhaAberta);
    }

    public boolean validarSenha(String senhaDigitada, PasswordEncoder codificador) {
        return senha != null && senhaDigitada != null && codificador.matches(senhaDigitada, senha);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
