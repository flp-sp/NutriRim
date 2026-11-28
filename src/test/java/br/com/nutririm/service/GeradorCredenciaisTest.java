package br.com.nutririm.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeradorCredenciaisTest {

    private final GeradorCredenciais gerador = new GeradorCredenciais();

    @Test
    void loginComPrimeiroEUltimoNome() {
        assertEquals("AlbertoSantos", gerador.gerarLoginBase("Alberto Silva Santos"));
    }

    @Test
    void loginSemAcentosEComMaiusculas() {
        assertEquals("JoaoPereira", gerador.gerarLoginBase("  joão d'ávila   pereira "));
    }

    @Test
    void loginDeNomeUnico() {
        assertEquals("Alberto", gerador.gerarLoginBase("alberto"));
    }

    @Test
    void nomeSemLetrasDaErro() {
        assertThrows(IllegalArgumentException.class, () -> gerador.gerarLoginBase("123 !!"));
    }

    @Test
    void loginLivreNaoGanhaSufixo() {
        assertEquals("AlbertoSantos", gerador.escolherLogin("AlbertoSantos", Set.of("MariaSouza")));
    }

    @Test
    void loginRepetidoGanhaSufixo001() {
        assertEquals("AlbertoSantos001", gerador.escolherLogin("AlbertoSantos", Set.of("AlbertoSantos")));
    }

    @Test
    void usaOPrimeiroSufixoLivre() {
        Set<String> existentes = Set.of("AlbertoSantos", "AlbertoSantos001", "AlbertoSantos003");
        assertEquals("AlbertoSantos002", gerador.escolherLogin("AlbertoSantos", existentes));
    }

    @Test
    void comparacaoDeLoginIgnoraMaiusculas() {
        assertEquals("AlbertoSantos001", gerador.escolherLogin("AlbertoSantos", Set.of("albertosantos")));
    }

    @Test
    void senhaTemOitoLetrasMaiusculasEMinusculas() {
        for (int i = 0; i < 200; i++) {
            String senha = gerador.gerarSenha();
            assertEquals(8, senha.length());
            assertTrue(senha.matches("[A-Za-z]{8}"), senha);
            assertTrue(senha.chars().anyMatch(Character::isUpperCase), senha);
            assertTrue(senha.chars().anyMatch(Character::isLowerCase), senha);
        }
    }

    @Test
    void senhasSaoAleatorias() {
        assertNotEquals(gerador.gerarSenha(), gerador.gerarSenha());
    }
}
