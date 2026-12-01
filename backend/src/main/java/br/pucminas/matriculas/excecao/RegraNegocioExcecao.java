package br.pucminas.matriculas.excecao;

public class RegraNegocioExcecao extends RuntimeException {

    public RegraNegocioExcecao(String mensagem) {
        super(mensagem);
    }
}
