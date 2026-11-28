package br.com.nutririm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstagioDoencaTest {

    @Test
    void converteCodigoDoBanco() {
        assertEquals(EstagioDoenca.G3A, EstagioDoenca.fromCodigo("G3a"));
        assertEquals(EstagioDoenca.G3B, EstagioDoenca.fromCodigo("g3b"));
        assertEquals(EstagioDoenca.G5, EstagioDoenca.fromCodigo("G5"));
    }

    @Test
    void codigoGravadoNoBanco() {
        assertEquals("G3a", EstagioDoenca.G3A.getCodigo());
    }

    @Test
    void codigoInvalidoDaErro() {
        assertThrows(IllegalArgumentException.class, () -> EstagioDoenca.fromCodigo("G6"));
    }
}
