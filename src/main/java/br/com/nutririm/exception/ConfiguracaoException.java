package br.com.nutririm.exception;

/** Configuração ausente ou inválida no arquivo .env. */
public class ConfiguracaoException extends RuntimeException {

    public ConfiguracaoException(String mensagem) {
        super(mensagem);
    }
}
