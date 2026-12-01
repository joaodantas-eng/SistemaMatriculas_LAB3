package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.modelo.Perfil;

public record LoginResposta(String token, String id, String nome, Perfil perfil) {
}
