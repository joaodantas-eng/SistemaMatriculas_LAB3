package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CursoRequisicao(
        @NotBlank(message = "Informe o nome do curso") String nome,
        @Positive(message = "O número de créditos precisa ser maior que zero") int creditos) {
}
