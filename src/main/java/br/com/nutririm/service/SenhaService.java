package br.com.nutririm.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hash e conferência de senhas com BCrypt. A senha pura nunca é gravada.
 */
public class SenhaService {

    // usado quando o usuário não existe, para o login demorar o mesmo tempo de uma senha errada
    private static final String HASH_FICTICIO = BCrypt.hashpw("usuario-inexistente", BCrypt.gensalt());

    public String gerarHash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt());
    }

    public boolean verificar(String senha, String hash) {
        if (senha == null) {
            return false;
        }
        if (hash == null) {
            BCrypt.checkpw(senha, HASH_FICTICIO);
            return false;
        }
        try {
            return BCrypt.checkpw(senha, hash);
        } catch (IllegalArgumentException e) {
            // hash gravado num formato que não é BCrypt
            return false;
        }
    }
}
