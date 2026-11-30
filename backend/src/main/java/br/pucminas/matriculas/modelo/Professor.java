package br.pucminas.matriculas.modelo;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("professores")
public class Professor extends Usuario {

    private String email;

    private String titulacao;

    public Professor() {
    }

    public Professor(String nome, String login, String email, String titulacao) {
        super(nome, login);
        this.email = email;
        this.titulacao = titulacao;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTitulacao() {
        return titulacao;
    }

    public void setTitulacao(String titulacao) {
        this.titulacao = titulacao;
    }
}
