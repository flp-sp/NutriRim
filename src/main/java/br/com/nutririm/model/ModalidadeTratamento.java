package br.com.nutririm.model;

/**
 * Tipo de tratamento atual do paciente.
 * No banco fica gravado o nome da constante (CONSERVADOR, HEMODIALISE...).
 */
public enum ModalidadeTratamento {

    CONSERVADOR("Conservador"),
    HEMODIALISE("Hemodiálise"),
    DIALISE_PERITONEAL("Diálise peritoneal"),
    POS_TRANSPLANTE("Pós-transplante");

    private final String descricao;

    ModalidadeTratamento(String descricao) {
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
