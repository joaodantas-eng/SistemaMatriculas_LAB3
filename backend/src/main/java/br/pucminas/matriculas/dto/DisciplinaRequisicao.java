package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequisicao(
        @NotBlank(message = "Informe o código da disciplina") String codigo,
        @NotBlank(message = "Informe o nome da disciplina") String nome,
        @Positive(message = "O número de créditos precisa ser maior que zero") int creditos,
        @NotBlank(message = "Escolha o curso da disciplina") String cursoId) {
}
