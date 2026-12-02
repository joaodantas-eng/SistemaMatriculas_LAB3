package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.modelo.TipoMatricula;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatriculaRequisicao(
        @NotBlank(message = "Escolha a turma") String turmaId,
        @NotNull(message = "Escolha se a disciplina é obrigatória ou optativa") TipoMatricula tipo) {
}
