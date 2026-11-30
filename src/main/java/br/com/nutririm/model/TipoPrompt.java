package br.com.nutririm.model;

/**
 * Tipo de prompt enviado ao chatbot.
 * O código é o valor gravado no banco: 'R' para refeição e 'D' para dúvida.
 */
public enum TipoPrompt {

    REFEICAO("R"),
    DUVIDA("D");

    private final String codigo;

    TipoPrompt(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    // converte o valor que vem do banco
    public static TipoPrompt fromCodigo(String codigo) {
        for (TipoPrompt tipo : values()) {
            if (tipo.codigo.equalsIgnoreCase(codigo)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de prompt inválido: " + codigo);
    }

    @Override
    public String toString() {
        return codigo;
    }
}
