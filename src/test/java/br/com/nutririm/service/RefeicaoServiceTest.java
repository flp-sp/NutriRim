package br.com.nutririm.service;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.Sexo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    // guarda para qual paciente e dia a métrica foi recalculada
    private static class MetricaDiariaDAOMemoria extends MetricaDiariaDAO {
        private final List<String> recalculos = new ArrayList<>();

        @Override
        public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) {
            recalculos.add(idPaciente + "@" + data);
            return new MetricaDiaria(idPaciente, data);
        }
    }

    private final RefeicaoDAOMemoria dao = new RefeicaoDAOMemoria();
    private final MetricaDiariaDAOMemoria metricaDAO = new MetricaDiariaDAOMemoria();
    private final RefeicaoService servico = new RefeicaoService(dao, metricaDAO);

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
    void registraParaOPacienteInformadoMesmoComOutroLogado() throws Exception {
        Paciente quemPerguntou = new Paciente(1, "Maria Souza", LocalDate.of(1970, 2, 1), Sexo.F);
        quemPerguntou.setId(7);
        // na sessão está o paciente 42 (Alberto)

        servico.registrar(new Refeicao("Arroz", 100, 5, 10, 10, 10), quemPerguntou);

        assertEquals(7, dao.salvas.get(0).getIdPaciente());
        assertEquals(List.of("7@" + dao.salvas.get(0).getDataHora().toLocalDate()), metricaDAO.recalculos);
    }

    @Test
    void recalculaAMetricaDoDiaDaRefeicao() throws Exception {
        Refeicao refeicao = new Refeicao("Jantar", 300, 10, 200, 300, 100);
        refeicao.setDataHora(LocalDateTime.of(2026, 11, 27, 20, 30));

        servico.registrar(refeicao);

        assertEquals(List.of("42@2026-11-27"), metricaDAO.recalculos);
    }

    @Test
    void falhaNoRecalculoNaoImpedeORegistro() throws Exception {
        MetricaDiariaDAO metricaComErro = new MetricaDiariaDAO() {
            @Override
            public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) throws DAOException {
                throw new DAOException("banco fora do ar");
            }
        };
        RefeicaoService servicoComErro = new RefeicaoService(dao, metricaComErro);

        servicoComErro.registrar(new Refeicao("Arroz", 100, 5, 10, 10, 10));

        assertEquals(1, dao.salvas.size());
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
        assertTrue(metricaDAO.recalculos.isEmpty());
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
