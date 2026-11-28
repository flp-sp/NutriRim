package br.com.nutririm.config;

import br.com.nutririm.exception.ConfiguracaoException;
import io.github.cdimascio.dotenv.Dotenv;

/**
 * Lê as variáveis do arquivo .env (ver .env.example).
 */
public final class Ambiente {

    // se o .env não existir o programa abre normalmente, o erro só aparece ao pedir uma chave
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private Ambiente() {
    }

    // chave obrigatória
    public static String obter(String chave) {
        String valor = DOTENV.get(chave);
        if (valor == null || valor.isBlank()) {
            throw new ConfiguracaoException("A variável " + chave + " não está definida no arquivo .env");
        }
        return valor;
    }

    // chave opcional, retorna o padrão se não tiver valor
    public static String obter(String chave, String padrao) {
        String valor = DOTENV.get(chave);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }
}
