package br.com.nutririm.controller;

/**
 * Telas do sistema e o arquivo FXML de cada uma (em resources/br/com/nutririm/view).
 */
public enum Tela {

    LOGIN("login.fxml"),
    CADASTRO_NUTRICIONISTA("cadastro-nutricionista.fxml"),
    PAINEL_NUTRICIONISTA("painel-nutricionista.fxml"),
    CADASTRO_PACIENTE("cadastro-paciente.fxml"),
    PAINEL_PACIENTE("painel-paciente.fxml"),
    CHATBOT("chatbot.fxml"),
    DASHBOARD("dashboard.fxml");

    private final String arquivo;

    Tela(String arquivo) {
        this.arquivo = arquivo;
    }

    public String getArquivo() {
        return arquivo;
    }
}
