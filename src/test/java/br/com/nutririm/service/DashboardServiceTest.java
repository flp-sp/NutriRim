package br.com.nutririm.service;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.ResumoDia;
import br.com.nutririm.model.Sexo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardServiceTest {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 28);

    // registra a ordem das chamadas para conferir que a métrica é recalculada antes da leitura
    private final List<String> chamadas = new ArrayList<>();

    private final MetricaDiariaDAO metricaDAO = new MetricaDiariaDAO() {
        @Override
        public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) {
            chamadas.add("recalcular " + idPaciente + " " + data);
            return new MetricaDiaria(idPaciente, data);
        }

        @Override
        public List<ConsumoNutriente> compararComPrescricao(int idPaciente, LocalDate data) {
            chamadas.add("comparar " + idPaciente + " " + data);
            return List.of(new ConsumoNutriente("Proteína", "g", 32.5, 60));
        }
    };

    private final RefeicaoDAO refeicaoDAO = new RefeicaoDAO() {
        @Override
        public ResumoDia resumirDia(int idPaciente, LocalDate data) {
            return new ResumoDia(1, 520);
        }

        @Override
        public List<Refeicao> listarPorPacienteEData(int idPaciente, LocalDate data) {
            return List.of(new Refeicao("Arroz", 520, 32.5, 480, 610, 340));
        }
    };

    private final DashboardService servico = new DashboardService(metricaDAO, refeicaoDAO);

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
    void juntaMetricaResumoERefeicoesDoPacienteLogado() throws Exception {
        DashboardService.ConsumoDoDia consumo = servico.carregar(DIA);

        assertEquals(List.of("recalcular 42 2026-11-28", "comparar 42 2026-11-28"), chamadas);
        assertEquals(DIA, consumo.data());
        assertEquals(32.5, consumo.nutrientes().get(0).consumido());
        assertEquals(1, consumo.resumo().quantidadeRefeicoes());
        assertEquals("Arroz", consumo.refeicoes().get(0).getDescricao());
    }

    @Test
    void soPacienteVeODashboard() {
        Sessao.getInstancia().encerrar();
        assertThrows(IllegalStateException.class, () -> servico.carregar(DIA));
    }
}
