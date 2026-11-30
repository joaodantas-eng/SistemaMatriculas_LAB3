package br.pucminas.matriculas.modelo;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document("turmas")
@CompoundIndex(name = "curriculo_disciplina", def = "{'curriculoId': 1, 'disciplinaId': 1}", unique = true)
public class Turma {

    public static final int MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;

    @Indexed
    private String curriculoId;

    private String semestre;

    private String cursoId;

    private String disciplinaId;

    @Indexed
    private String professorId;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valor;

    private int inscritos;

    private SituacaoTurma situacao = SituacaoTurma.ABERTA;

    public Turma() {
    }

    public Turma(Curriculo curriculo, String disciplinaId, String professorId, BigDecimal valor) {
        this.curriculoId = curriculo.getId();
        this.semestre = curriculo.getSemestre();
        this.cursoId = curriculo.getCursoId();
        this.disciplinaId = disciplinaId;
        this.professorId = professorId;
        this.valor = valor;
    }

    public boolean aceitaInscricoes() {
        return situacao == SituacaoTurma.ABERTA && inscritos < MAXIMO_ALUNOS;
    }

    public int vagasRestantes() {
        return Math.max(0, MAXIMO_ALUNOS - inscritos);
    }

    public SituacaoTurma resultadoDoPeriodo() {
        return inscritos >= MINIMO_ALUNOS ? SituacaoTurma.ATIVA : SituacaoTurma.CANCELADA;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public void setCurriculoId(String curriculoId) {
        this.curriculoId = curriculoId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public int getInscritos() {
        return inscritos;
    }

    public void setInscritos(int inscritos) {
        this.inscritos = inscritos;
    }

    public SituacaoTurma getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoTurma situacao) {
        this.situacao = situacao;
    }
}
