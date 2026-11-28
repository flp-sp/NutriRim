package br.com.nutririm.model;

/**
 * Profissional que cadastra os pacientes e define as prescrições.
 * Faz login pelo e-mail.
 */
public class Nutricionista extends Usuario {

    private String email;

    public Nutricionista() {
    }

    // usado no cadastro, antes de ter id e hash
    public Nutricionista(String nome, String email) {
        super(nome);
        this.email = email;
    }

    // usado ao ler do banco
    public Nutricionista(int id, String nome, String email, String senhaHash) {
        super(id, nome, senhaHash);
        this.email = email;
    }

    @Override
    public String getIdentificadorLogin() {
        return email;
    }

    @Override
    public String getDescricaoPapel() {
        return "Nutricionista";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
