package br.pucminas.matriculas.excecao;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorErros {

    @ExceptionHandler(RegraNegocioExcecao.class)
    public ResponseEntity<RespostaErro> regraNegocio(RegraNegocioExcecao erro) {
        return responder(HttpStatus.UNPROCESSABLE_CONTENT, erro.getMessage());
    }

    @ExceptionHandler(NaoEncontradoExcecao.class)
    public ResponseEntity<RespostaErro> naoEncontrado(NaoEncontradoExcecao erro) {
        return responder(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(CredenciaisInvalidasExcecao.class)
    public ResponseEntity<RespostaErro> credenciaisInvalidas(CredenciaisInvalidasExcecao erro) {
        return responder(HttpStatus.UNAUTHORIZED, erro.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> dadosInvalidos(MethodArgumentNotValidException erro) {
        String mensagem = erro.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(campo -> campo.getDefaultMessage())
                .orElse("Dados inválidos");
        return responder(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErro> corpoIlegivel(HttpMessageNotReadableException erro) {
        return responder(HttpStatus.BAD_REQUEST, "Dados da requisição em formato inválido");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<RespostaErro> duplicado(DuplicateKeyException erro) {
        return responder(HttpStatus.CONFLICT, "Já existe um registro com esses dados");
    }

    private static ResponseEntity<RespostaErro> responder(HttpStatus situacao, String mensagem) {
        return ResponseEntity.status(situacao).body(new RespostaErro(mensagem));
    }
}
