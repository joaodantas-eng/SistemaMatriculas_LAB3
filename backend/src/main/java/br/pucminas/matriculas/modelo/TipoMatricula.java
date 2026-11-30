package br.pucminas.matriculas.modelo;

public enum TipoMatricula {
    OBRIGATORIA(4),
    OPTATIVA(2);

    private final int limitePorSemestre;

    TipoMatricula(int limitePorSemestre) {
        this.limitePorSemestre = limitePorSemestre;
    }

    public int getLimitePorSemestre() {
        return limitePorSemestre;
    }
}
