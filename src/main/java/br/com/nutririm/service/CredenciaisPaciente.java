package br.com.nutririm.service;

/**
 * Login e senha gerados no cadastro. A senha só existe aqui, em texto puro, para ser mostrada uma vez
 * ao nutricionista; no banco fica apenas o hash.
 */
public record CredenciaisPaciente(String login, String senha) {
}
