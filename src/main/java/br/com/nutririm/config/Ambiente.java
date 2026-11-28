package br.com.nutririm.config;

import br.com.nutririm.exception.ConfiguracaoException;
import io.github.cdimascio.dotenv.Dotenv;

/**
 * Lê as configurações do arquivo .env (veja .env.example).
 * Uma variável de ambiente do sistema com o mesmo nome tem prioridade sobre o arquivo.
 */
public final class Ambiente {

    // Carregado uma vez; sem .env o sistema ainda abre, e o erro aparece só quando a chave for usada
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private Ambiente() {
    }

    /**
     * Retorna o valor obrigatório de uma chave.
     *
     * @throws ConfiguracaoException se a chave não estiver definida ou estiver vazia
     */
    public static String obter(String chave) {
        String valor = DOTENV.get(chave);
        if (valor == null || valor.isBlank()) {
            throw new ConfiguracaoException("A variável " + chave + " não está definida no arquivo .env");
        }
        return valor;
    }

    /** Retorna o valor de uma chave opcional, ou o valor padrão se ela não estiver definida. */
    public static String obter(String chave, String padrao) {
        String valor = DOTENV.get(chave);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }
}
