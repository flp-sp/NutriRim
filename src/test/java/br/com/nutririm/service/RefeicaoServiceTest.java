package br.com.nutririm.service;

import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.Sexo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefeicaoServiceTest {

    private static class RefeicaoDAOMemoria extends RefeicaoDAO {
        private final List<Refeicao> salvas = new ArrayList<>();

        @Override
        public void salvar(Refeicao refeicao) {
            salvas.add(refeicao);
        }
    }

    private final RefeicaoDAOMemoria dao = new RefeicaoDAOMemoria();
    private final RefeicaoService servico = new RefeicaoService(dao);

    @BeforeEach
    void entrarComoPaciente() {
        Paciente paciente = new Paciente(1, "Alberto Silva Santos", LocalDate.of(1960, 3, 10), Sexo.M);
        paciente.setId(42);
        Sessao.getInstancia().iniciar(paciente);
    }

    @AfterEach
    void sair() {
        Sessao.getInstancia().encerrar();
    }

    @Test
    void salvaComIdDoPacienteLogadoEDataHora() throws Exception {
        Refeicao refeicao = new Refeicao("Arroz e feijão", 400, 15, 300, 500, 200);
        refeicao.setIdPaciente(999);   // valor vindo de fora é ignorado

        servico.registrar(refeicao);

        assertEquals(42, dao.salvas.get(0).getIdPaciente());
        assertNotNull(dao.salvas.get(0).getDataHora());
    }

    @Test
    void descricaoLongaEhCortadaNoTamanhoDaColuna() throws Exception {
        servico.registrar(new Refeicao("x".repeat(350), 1, 1, 1, 1, 1));
        assertEquals(300, dao.salvas.get(0).getDescricao().length());
    }

    @Test
    void recusaValorNegativo() {
        assertThrows(ValidacaoException.class, () -> servico.registrar(new Refeicao("Arroz", 100, -1, 1, 1, 1)));
        assertTrue(dao.salvas.isEmpty());
    }

    @Test
    void recusaDescricaoVazia() {
        assertThrows(ValidacaoException.class, () -> servico.registrar(new Refeicao("  ", 100, 1, 1, 1, 1)));
    }

    @Test
    void nutricionistaNaoRegistraRefeicao() {
        Sessao.getInstancia().encerrar();
        assertThrows(IllegalStateException.class, () -> servico.registrar(new Refeicao("Arroz", 1, 1, 1, 1, 1)));
    }
}
