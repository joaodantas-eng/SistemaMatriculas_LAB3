package br.pucminas.matriculas.modelo;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("curriculos")
@CompoundIndex(name = "semestre_curso", def = "{'semestre': 1, 'cursoId': 1}", unique = true)
public class Curriculo {

    @Id
    private String id;

    private String semestre;

    private String cursoId;

    private PeriodoMatricula periodoMatricula;

    private SituacaoCurriculo situacao = SituacaoCurriculo.ABERTO;

    private LocalDateTime encerradoEm;

    public Curriculo() {
    }

    public Curriculo(String semestre, String cursoId, PeriodoMatricula periodoMatricula) {
        this.semestre = semestre;
        this.cursoId = cursoId;
        this.periodoMatricula = periodoMatricula;
    }

    public boolean aceitaMatriculas(LocalDateTime agora) {
        return situacao == SituacaoCurriculo.ABERTO && periodoMatricula.contem(agora);
    }

    public boolean estaEncerrado() {
        return situacao == SituacaoCurriculo.ENCERRADO;
    }

    public void encerrar(LocalDateTime agora) {
        this.situacao = SituacaoCurriculo.ENCERRADO;
        this.encerradoEm = agora;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public PeriodoMatricula getPeriodoMatricula() {
        return periodoMatricula;
    }

    public void setPeriodoMatricula(PeriodoMatricula periodoMatricula) {
        this.periodoMatricula = periodoMatricula;
    }

    public SituacaoCurriculo getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoCurriculo situacao) {
        this.situacao = situacao;
    }

    public LocalDateTime getEncerradoEm() {
        return encerradoEm;
    }

    public void setEncerradoEm(LocalDateTime encerradoEm) {
        this.encerradoEm = encerradoEm;
    }
}
