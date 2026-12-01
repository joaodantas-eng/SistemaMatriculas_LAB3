package br.pucminas.matriculas.dto;

public record AlunoResposta(
        String id,
        String nome,
        String login,
        String matricula,
        String email,
        String cursoId,
        String curso) {
}
