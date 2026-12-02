package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;

import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.modelo.TipoMatricula;

public record MatriculaResposta(
        String id,
        String semestre,
        TipoMatricula tipo,
        SituacaoMatricula situacao,
        LocalDateTime realizadaEm,
        LocalDateTime canceladaEm,
        TurmaResposta turma) {
}
