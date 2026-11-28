package br.com.nutririm.service;

import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.service.chatbot.HistoricoConversa;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessaoTest {

    private final Sessao sessao = Sessao.getInstancia();

    private static Paciente paciente(int id) {
        Paciente paciente = new Paciente(1, "Paciente " + id, LocalDate.of(1960, 3, 10), Sexo.M);
        paciente.setId(id);
        return paciente;
    }

    @AfterEach
    void sair() {
        sessao.encerrar();
    }

    @Test
    void cadaLoginGanhaUmaMemoriaNova() {
        sessao.iniciar(paciente(1));
        HistoricoConversa primeira = sessao.getHistoricoConversa();
        primeira.adicionar(true, "pergunta");

        sessao.iniciar(paciente(2));

        assertNotSame(primeira, sessao.getHistoricoConversa());
        assertTrue(sessao.getHistoricoConversa().listar().isEmpty());
    }

    @Test
    void mesmoUsuarioComparaTipoEId() {
        sessao.iniciar(paciente(1));

        assertTrue(sessao.isMesmoUsuario(paciente(1)));
        assertFalse(sessao.isMesmoUsuario(paciente(2)));
        // nutricionista com o mesmo número de id não é o mesmo usuário
        assertFalse(sessao.isMesmoUsuario(new Nutricionista(1, "Helena", "helena@clinica.com", "hash")));
    }

    @Test
    void ninguemLogadoNaoEhOMesmoUsuario() {
        assertFalse(sessao.isMesmoUsuario(paciente(1)));
    }
}
