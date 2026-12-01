package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CurriculoRequisicao(
        @NotBlank(message = "Informe o semestre")
        @Pattern(regexp = "\\d{4}/[12]", message = "O semestre deve estar no formato 2027/1") String semestre,
        @NotBlank(message = "Escolha o curso") String cursoId,
        @NotNull(message = "Informe o início do período de matrículas") LocalDateTime inicioMatriculas,
        @NotNull(message = "Informe o fim do período de matrículas") LocalDateTime fimMatriculas,
        @NotEmpty(message = "Adicione pelo menos uma disciplina ao currículo") List<@Valid OfertaRequisicao> ofertas) {
}
