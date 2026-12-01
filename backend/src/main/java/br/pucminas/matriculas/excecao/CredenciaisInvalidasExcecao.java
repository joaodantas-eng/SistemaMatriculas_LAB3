package br.pucminas.matriculas.excecao;

public class CredenciaisInvalidasExcecao extends RuntimeException {

    public CredenciaisInvalidasExcecao() {
        super("Usuário ou senha inválidos");
    }
}
