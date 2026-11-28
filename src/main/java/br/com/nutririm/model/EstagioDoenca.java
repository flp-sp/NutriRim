package br.com.nutririm.model;

/**
 * Estágio da doença renal crônica (G1 a G5).
 * O código é o valor gravado no banco ("G3a", "G3b"...).
 */
public enum EstagioDoenca {

    G1("G1"),
    G2("G2"),
    G3A("G3a"),
    G3B("G3b"),
    G4("G4"),
    G5("G5");

    private final String codigo;

    EstagioDoenca(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    // converte o valor que vem do banco
    public static EstagioDoenca fromCodigo(String codigo) {
        for (EstagioDoenca estagio : values()) {
            if (estagio.codigo.equalsIgnoreCase(codigo)) {
                return estagio;
            }
        }
        throw new IllegalArgumentException("Estágio da doença inválido: " + codigo);
    }

    @Override
    public String toString() {
        return codigo;
    }
}
