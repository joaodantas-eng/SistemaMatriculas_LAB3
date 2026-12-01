package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.pucminas.matriculas.modelo.SituacaoCurriculo;

public record CurriculoResposta(
        String id,
        String semestre,
        String cursoId,
        String curso,
        LocalDateTime inicioMatriculas,
        LocalDateTime fimMatriculas,
        SituacaoCurriculo situacao,
        boolean emPeriodoDeMatricula,
        List<TurmaResposta> turmas) {
}
