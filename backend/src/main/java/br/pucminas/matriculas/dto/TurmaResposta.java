package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import br.pucminas.matriculas.modelo.SituacaoTurma;

public record TurmaResposta(
        String id,
        String semestre,
        String disciplinaId,
        String codigo,
        String disciplina,
        int creditos,
        String professorId,
        String professor,
        BigDecimal valor,
        int inscritos,
        int vagas,
        SituacaoTurma situacao) {
}
