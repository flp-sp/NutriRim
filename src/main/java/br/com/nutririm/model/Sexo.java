package br.com.nutririm.model;

/**
 * Sexo do paciente, usado nos cálculos de TFGe e de necessidade energética.
 * No banco fica gravado como 'M' ou 'F' (o nome da constante).
 */
public enum Sexo {

    M("Masculino"),
    F("Feminino");

    private final String descricao;

    Sexo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
