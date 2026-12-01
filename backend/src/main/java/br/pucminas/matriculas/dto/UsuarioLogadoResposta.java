package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.modelo.Perfil;

public record UsuarioLogadoResposta(String id, String nome, String login, Perfil perfil) {
}
