package br.com.nutririm.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SenhaServiceTest {

    private final SenhaService senhaService = new SenhaService();

    @Test
    void hashNaoGuardaASenhaPura() {
        String hash = senhaService.gerarHash("senha123");
        assertNotEquals("senha123", hash);
        assertTrue(hash.startsWith("$2a$"));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentes() {
        assertNotEquals(senhaService.gerarHash("senha123"), senhaService.gerarHash("senha123"));
    }

    @Test
    void confereSenhaCertaEErrada() {
        String hash = senhaService.gerarHash("senha123");
        assertTrue(senhaService.verificar("senha123", hash));
        assertFalse(senhaService.verificar("senha124", hash));
    }

    @Test
    void hashInvalidoOuNuloNaoPassa() {
        assertFalse(senhaService.verificar("senha123", "texto-qualquer"));
        assertFalse(senhaService.verificar("senha123", null));
        assertFalse(senhaService.verificar(null, senhaService.gerarHash("senha123")));
    }
}
