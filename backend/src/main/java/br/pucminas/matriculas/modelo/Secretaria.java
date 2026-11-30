package br.pucminas.matriculas.modelo;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("secretaria")
public class Secretaria extends Usuario {

    private String setor;

    public Secretaria() {
    }

    public Secretaria(String nome, String login, String setor) {
        super(nome, login);
        this.setor = setor;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.SECRETARIA;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }
}
