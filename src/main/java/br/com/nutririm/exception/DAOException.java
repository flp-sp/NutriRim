package br.com.nutririm.exception;

/** Erro ao acessar o banco de dados. */
public class DAOException extends Exception {

    public DAOException(String mensagem) {
        super(mensagem);
    }

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
