package br.com.nutririm.exception;

import java.sql.SQLException;

/** Erro ao acessar o banco de dados. */
public class DAOException extends Exception {

    // código do PostgreSQL para valor repetido em coluna UNIQUE
    private static final String VIOLACAO_UNICIDADE = "23505";

    public DAOException(String mensagem) {
        super(mensagem);
    }

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    // true quando o erro foi um valor repetido em coluna única (ex.: login ou e-mail)
    public boolean violouUnicidade() {
        return getCause() instanceof SQLException sql && VIOLACAO_UNICIDADE.equals(sql.getSQLState());
    }
}
