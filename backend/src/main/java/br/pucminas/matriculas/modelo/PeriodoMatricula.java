package br.pucminas.matriculas.modelo;

import java.time.LocalDateTime;

public class PeriodoMatricula {

    private LocalDateTime inicio;

    private LocalDateTime fim;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(LocalDateTime inicio, LocalDateTime fim) {
        this.inicio = inicio;
        this.fim = fim;
    }

    public boolean contem(LocalDateTime momento) {
        return !momento.isBefore(inicio) && !momento.isAfter(fim);
    }

    public boolean jaTerminou(LocalDateTime momento) {
        return momento.isAfter(fim);
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }
}
