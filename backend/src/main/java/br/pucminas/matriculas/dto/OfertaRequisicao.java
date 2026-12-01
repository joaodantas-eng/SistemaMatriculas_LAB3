package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record OfertaRequisicao(
        @NotBlank(message = "Escolha a disciplina da turma") String disciplinaId,
        @NotBlank(message = "Escolha o professor da turma") String professorId,
        @NotNull(message = "Informe o valor da disciplina")
        @PositiveOrZero(message = "O valor não pode ser negativo") BigDecimal valor) {
}
