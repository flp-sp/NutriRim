package br.com.nutririm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsumoNutrienteTest {

    @Test
    void percentualERestante() {
        ConsumoNutriente proteina = new ConsumoNutriente("Proteína", "g", 32.5, 60);
        assertEquals(54.17, proteina.percentual(), 0.01);
        assertEquals(27.5, proteina.restante(), 0.001);
    }

    @Test
    void acimaDoLimitePassaDeCemERestanteZera() {
        ConsumoNutriente sodio = new ConsumoNutriente("Sódio", "mg", 2500, 2000);
        assertEquals(125, sodio.percentual(), 0.001);
        assertEquals(0, sodio.restante());
    }

    @Test
    void limiteZeradoNaoDividePorZero() {
        assertEquals(0, new ConsumoNutriente("Fósforo", "mg", 100, 0).percentual());
    }
}
