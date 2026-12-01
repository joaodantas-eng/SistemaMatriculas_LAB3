package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfessorRequisicao(
        @NotBlank(message = "Informe o nome") String nome,
        @NotBlank(message = "Informe o usuário de acesso") String login,
        @Size(min = 6, message = "A senha precisa ter pelo menos 6 caracteres") String senha,
        @Email(message = "E-mail inválido") String email,
        String titulacao) {
}
