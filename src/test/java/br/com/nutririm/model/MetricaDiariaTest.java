package br.com.nutririm.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricaDiariaTest {

    @Test
    void somaAsRefeicoesDoDia() {
        MetricaDiaria metrica = new MetricaDiaria(1, LocalDate.of(2026, 11, 28));
        metrica.adicionar(new Refeicao("Arroz, frango e salada", 520, 32.5, 480, 610, 340));
        metrica.adicionar(new Refeicao("Pão com queijo", 300, 12, 550, 150, 200));

        assertEquals(44.5, metrica.getTotalProteina(), 0.001);
        assertEquals(1030, metrica.getTotalSodio(), 0.001);
        assertEquals(760, metrica.getTotalPotassio(), 0.001);
        assertEquals(540, metrica.getTotalFosforo(), 0.001);
    }
}
