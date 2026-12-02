package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.modelo.TipoMatricula;

public record AlunoDaTurmaResposta(String id, String nome, String matricula, String email, TipoMatricula tipo) {
}
