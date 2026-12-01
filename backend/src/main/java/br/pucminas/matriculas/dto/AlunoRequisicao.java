package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlunoRequisicao(
        @NotBlank(message = "Informe o nome") String nome,
        @NotBlank(message = "Informe o usuário de acesso") String login,
        @Size(min = 6, message = "A senha precisa ter pelo menos 6 caracteres") String senha,
        @NotBlank(message = "Informe a matrícula do aluno") String matricula,
        @Email(message = "E-mail inválido") String email,
        @NotBlank(message = "Escolha o curso do aluno") String cursoId) {
}
