package br.com.nutririm.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacienteTest {

    private Paciente novoPaciente(LocalDate nascimento) {
        return new Paciente(1, "Alberto Silva Santos", nascimento, Sexo.M);
    }

    @Test
    void idadeQuandoJaFezAniversarioNoAno() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 3, 10));
        assertEquals(66, paciente.calcularIdade(LocalDate.of(2026, 11, 28)));
    }

    @Test
    void idadeQuandoAindaNaoFezAniversarioNoAno() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 12, 15));
        assertEquals(65, paciente.calcularIdade(LocalDate.of(2026, 11, 28)));
    }

    @Test
    void idadeNoDiaDoAniversario() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 11, 28));
        assertEquals(66, paciente.calcularIdade(LocalDate.of(2026, 11, 28)));
    }

    @Test
    void idadeSemDataDeNascimentoDaErro() {
        Paciente paciente = new Paciente();
        assertThrows(IllegalStateException.class, () -> paciente.calcularIdade(LocalDate.of(2026, 11, 28)));
    }

    @Test
    void imcComPesoEAltura() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 3, 10));
        paciente.setPesoKg(70);
        paciente.setAlturaCm(175);
        // 70 / 1,75² = 22,857...
        assertEquals(22.86, paciente.calcularImc(), 0.01);
    }

    @Test
    void imcComAlturaZeradaDaErro() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 3, 10));
        paciente.setPesoKg(70);
        assertThrows(IllegalStateException.class, paciente::calcularImc);
    }

    @Test
    void restricaoHidricaEhOpcional() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 3, 10));
        assertFalse(paciente.temRestricaoHidrica());
        paciente.setLimiteLiquidos(1000.0);
        assertTrue(paciente.temRestricaoHidrica());
    }

    @Test
    void identificadorDeLoginDoPacienteEhOLogin() {
        Paciente paciente = novoPaciente(LocalDate.of(1960, 3, 10));
        paciente.setLogin("AlbertoSantos");
        assertEquals("AlbertoSantos", paciente.getIdentificadorLogin());
    }
}
