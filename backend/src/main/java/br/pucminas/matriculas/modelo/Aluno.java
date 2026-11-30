package br.pucminas.matriculas.modelo;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("alunos")
public class Aluno extends Usuario {

    @Indexed(unique = true)
    private String matricula;

    private String email;

    private String cursoId;

    public Aluno() {
    }

    public Aluno(String nome, String login, String matricula, String email, String cursoId) {
        super(nome, login);
        this.matricula = matricula;
        this.email = email;
        this.cursoId = cursoId;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ALUNO;
    }

    public boolean pertenceAoCurso(String idCurso) {
        return cursoId != null && cursoId.equals(idCurso);
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
