package br.pucminas.matriculas.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("disciplinas")
public class Disciplina {

    @Id
    private String id;

    @Indexed(unique = true)
    private String codigo;

    private String nome;

    private int creditos;

    @Indexed
    private String cursoId;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, int creditos, String cursoId) {
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.cursoId = cursoId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
