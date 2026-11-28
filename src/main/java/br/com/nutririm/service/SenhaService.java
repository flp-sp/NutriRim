package br.com.nutririm.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hash e conferência de senhas com BCrypt. A senha pura nunca é gravada.
 */
public class SenhaService {

    public String gerarHash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt());
    }

    public boolean verificar(String senha, String hash) {
        if (senha == null || hash == null) {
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
