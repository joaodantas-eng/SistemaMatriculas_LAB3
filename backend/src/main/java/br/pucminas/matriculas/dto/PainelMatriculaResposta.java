package br.pucminas.matriculas.dto;

import java.util.List;

public record PainelMatriculaResposta(
        CurriculoResposta curriculo,
        List<MatriculaResposta> matriculasDoSemestre,
        long obrigatoriasUsadas,
        long optativasUsadas,
        int limiteObrigatorias,
        int limiteOptativas) {
}
