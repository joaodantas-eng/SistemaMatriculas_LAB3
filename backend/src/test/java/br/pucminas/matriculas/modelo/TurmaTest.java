package br.pucminas.matriculas.modelo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TurmaTest {

    @Test
    void ficaAtivaComPeloMenosTresInscritos() {
        Turma turma = new Turma();
        turma.setInscritos(3);
        assertThat(turma.resultadoDoPeriodo()).isEqualTo(SituacaoTurma.ATIVA);
    }

    @Test
    void ehCanceladaComMenosDeTresInscritos() {
        Turma turma = new Turma();
        turma.setInscritos(2);
        assertThat(turma.resultadoDoPeriodo()).isEqualTo(SituacaoTurma.CANCELADA);
    }

    @Test
    void naoAceitaInscricoesAoAtingirSessentaAlunos() {
        Turma turma = new Turma();
        turma.setInscritos(59);
        assertThat(turma.aceitaInscricoes()).isTrue();
        turma.setInscritos(60);
        assertThat(turma.aceitaInscricoes()).isFalse();
        assertThat(turma.vagasRestantes()).isZero();
    }
}
