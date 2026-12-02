package br.pucminas.matriculas.modelo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class CurriculoTest {

    private final LocalDateTime inicio = LocalDateTime.of(2027, 1, 10, 0, 0);
    private final LocalDateTime fim = LocalDateTime.of(2027, 1, 20, 23, 59);

    @Test
    void aceitaMatriculasDentroDoPeriodo() {
        Curriculo curriculo = new Curriculo("2027/1", "curso", new PeriodoMatricula(inicio, fim));
        assertThat(curriculo.aceitaMatriculas(inicio)).isTrue();
        assertThat(curriculo.aceitaMatriculas(fim)).isTrue();
        assertThat(curriculo.aceitaMatriculas(inicio.minusMinutes(1))).isFalse();
        assertThat(curriculo.aceitaMatriculas(fim.plusMinutes(1))).isFalse();
    }

    @Test
    void naoAceitaMatriculasDepoisDeEncerrado() {
        Curriculo curriculo = new Curriculo("2027/1", "curso", new PeriodoMatricula(inicio, fim));
        curriculo.encerrar(inicio.plusDays(1));
        assertThat(curriculo.aceitaMatriculas(inicio.plusDays(2))).isFalse();
        assertThat(curriculo.estaEncerrado()).isTrue();
    }

    @Test
    void limitesDeDisciplinasPorSemestre() {
        assertThat(TipoMatricula.OBRIGATORIA.getLimitePorSemestre()).isEqualTo(4);
        assertThat(TipoMatricula.OPTATIVA.getLimitePorSemestre()).isEqualTo(2);
    }
}
