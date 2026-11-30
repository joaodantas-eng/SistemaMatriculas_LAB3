package br.pucminas.matriculas.modelo;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("matriculas")
@CompoundIndexes({
    @CompoundIndex(name = "aluno_semestre", def = "{'alunoId': 1, 'semestre': 1}"),
    @CompoundIndex(name = "turma_situacao", def = "{'turmaId': 1, 'situacao': 1}")
})
public class Matricula {

    @Id
    private String id;

    private String alunoId;

    private String turmaId;

    private String semestre;

    private TipoMatricula tipo;

    private SituacaoMatricula situacao = SituacaoMatricula.ATIVA;

    private LocalDateTime realizadaEm;

    private LocalDateTime canceladaEm;

    public Matricula() {
    }

    public Matricula(String alunoId, Turma turma, TipoMatricula tipo, LocalDateTime agora) {
        this.alunoId = alunoId;
        this.turmaId = turma.getId();
        this.semestre = turma.getSemestre();
        this.tipo = tipo;
        this.realizadaEm = agora;
    }

    public boolean estaAtiva() {
        return situacao == SituacaoMatricula.ATIVA;
    }

    public void cancelar(LocalDateTime agora) {
        this.situacao = SituacaoMatricula.CANCELADA;
        this.canceladaEm = agora;
    }

    public void cancelarPorDisciplinaCancelada(LocalDateTime agora) {
        this.situacao = SituacaoMatricula.DISCIPLINA_CANCELADA;
        this.canceladaEm = agora;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getTurmaId() {
        return turmaId;
    }

    public void setTurmaId(String turmaId) {
        this.turmaId = turmaId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public TipoMatricula getTipo() {
        return tipo;
    }

    public void setTipo(TipoMatricula tipo) {
        this.tipo = tipo;
    }

    public SituacaoMatricula getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoMatricula situacao) {
        this.situacao = situacao;
    }

    public LocalDateTime getRealizadaEm() {
        return realizadaEm;
    }

    public void setRealizadaEm(LocalDateTime realizadaEm) {
        this.realizadaEm = realizadaEm;
    }

    public LocalDateTime getCanceladaEm() {
        return canceladaEm;
    }

    public void setCanceladaEm(LocalDateTime canceladaEm) {
        this.canceladaEm = canceladaEm;
    }
}
