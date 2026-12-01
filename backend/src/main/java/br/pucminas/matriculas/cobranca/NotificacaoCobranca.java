package br.pucminas.matriculas.cobranca;

import java.util.List;

import br.pucminas.matriculas.modelo.ItemCobranca;

public record NotificacaoCobranca(String alunoId, String semestre, List<ItemCobranca> itens) {
}
