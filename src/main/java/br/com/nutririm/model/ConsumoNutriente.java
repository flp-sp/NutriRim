package br.com.nutririm.model;

/**
 * Quanto o paciente consumiu de um nutriente no dia, comparado ao limite da prescrição.
 *
 * @param nutriente nome mostrado na tela (Proteína, Sódio...)
 * @param unidade   g ou mg
 * @param consumido total do dia (métrica diária)
 * @param limite    limite diário da prescrição vigente
 */
public record ConsumoNutriente(String nutriente, String unidade, double consumido, double limite) {

    // porcentagem do limite já consumida (pode passar de 100)
    public double percentual() {
        return limite <= 0 ? 0 : consumido / limite * 100;
    }

    public double restante() {
        return Math.max(0, limite - consumido);
    }
}
