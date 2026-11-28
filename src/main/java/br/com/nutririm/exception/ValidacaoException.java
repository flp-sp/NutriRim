package br.com.nutririm.exception;

/** Dado informado pelo usuário que não passou na validação. A mensagem é mostrada na tela. */
public class ValidacaoException extends Exception {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
