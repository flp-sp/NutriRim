package br.com.nutririm.model;

/**
 * Quantidade de refeições e calorias somadas de um dia.
 */
public record ResumoDia(int quantidadeRefeicoes, double totalCalorias) {

    public static ResumoDia vazio() {
        return new ResumoDia(0, 0);
    }
}
