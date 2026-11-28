package br.com.nutririm.service;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gera o login e a senha do paciente no cadastro.
 */
public class GeradorCredenciais {

    private static final int TAMANHO_SENHA = 8;
    private static final int TAMANHO_MAXIMO_LOGIN = 60;   // tamanho da coluna login
    private static final int MAIOR_SUFIXO = 999;
    private static final String MAIUSCULAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijklmnopqrstuvwxyz";

    private final SecureRandom aleatorio = new SecureRandom();

    // primeiro e último nome sem espaços: "Alberto Silva Santos" -> "AlbertoSantos"
    public String gerarLoginBase(String nomeCompleto) {
        List<String> partes = separarNomes(nomeCompleto);
        if (partes.isEmpty()) {
            throw new IllegalArgumentException("O nome não tem letras para formar o login");
        }
        String primeiro = capitalizar(partes.get(0));
        String base = partes.size() == 1 ? primeiro : primeiro + capitalizar(partes.get(partes.size() - 1));

        // deixa espaço para o sufixo de 3 dígitos
        int limite = TAMANHO_MAXIMO_LOGIN - 3;
        return base.length() > limite ? base.substring(0, limite) : base;
    }

    // usa a base se estiver livre; senão, o primeiro sufixo livre (base001, base002...)
    public String escolherLogin(String base, Set<String> loginsExistentes) {
        Set<String> usados = loginsExistentes.stream()
                .map(login -> login.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        if (!usados.contains(base.toLowerCase(Locale.ROOT))) {
            return base;
        }
        for (int numero = 1; numero <= MAIOR_SUFIXO; numero++) {
            String candidato = base + String.format("%03d", numero);
            if (!usados.contains(candidato.toLowerCase(Locale.ROOT))) {
                return candidato;
            }
        }
        throw new IllegalStateException("Não há mais sufixos livres para o login " + base);
    }

    // 8 letras aleatórias, com pelo menos uma maiúscula e uma minúscula
    public String gerarSenha() {
        List<Character> letras = new ArrayList<>();
        letras.add(sortear(MAIUSCULAS));
        letras.add(sortear(MINUSCULAS));
        String todas = MAIUSCULAS + MINUSCULAS;
        while (letras.size() < TAMANHO_SENHA) {
            letras.add(sortear(todas));
        }
        Collections.shuffle(letras, aleatorio);

        StringBuilder senha = new StringBuilder();
        letras.forEach(senha::append);
        return senha.toString();
    }

    private char sortear(String opcoes) {
        return opcoes.charAt(aleatorio.nextInt(opcoes.length()));
    }

    // tira acentos e troca o que não for letra por espaço ("João D'Ávila" -> [Joao, D, Avila])
    private static List<String> separarNomes(String nomeCompleto) {
        if (nomeCompleto == null) {
            return List.of();
        }
        String semAcento = Normalizer.normalize(nomeCompleto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String soLetras = semAcento.replaceAll("[^A-Za-z]", " ").strip();
        return soLetras.isEmpty() ? List.of() : List.of(soLetras.split("\\s+"));
    }

    private static String capitalizar(String nome) {
        return nome.substring(0, 1).toUpperCase(Locale.ROOT) + nome.substring(1).toLowerCase(Locale.ROOT);
    }
}
