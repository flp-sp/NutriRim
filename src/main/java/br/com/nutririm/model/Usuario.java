package br.com.nutririm.model;

/**
 * Base para quem faz login no sistema (nutricionista e paciente).
 * Guarda o que os dois têm em comum: id, nome e o hash da senha.
 */
public abstract class Usuario {

    private int id;
    private String nome;
    private String senhaHash;

    protected Usuario() {
    }

    protected Usuario(String nome) {
        this.nome = nome;
    }

    protected Usuario(int id, String nome, String senhaHash) {
        this.id = id;
        this.nome = nome;
        this.senhaHash = senhaHash;
    }

    // e-mail para o nutricionista, login gerado para o paciente
    public abstract String getIdentificadorLogin();

    // "Nutricionista" ou "Paciente", usado nas telas
    public abstract String getDescricaoPapel();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    @Override
    public String toString() {
        return nome;
    }
}
