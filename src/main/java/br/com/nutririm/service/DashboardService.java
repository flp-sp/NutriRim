package br.com.nutririm.service;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.ResumoDia;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados do dashboard de consumo diário do paciente logado.
 */
public class DashboardService {

    /** Tudo o que a tela do dashboard mostra para um dia. */
    public record ConsumoDoDia(LocalDate data, List<ConsumoNutriente> nutrientes, ResumoDia resumo,
                               List<Refeicao> refeicoes) {
    }

    private final MetricaDiariaDAO metricaDAO;
    private final RefeicaoDAO refeicaoDAO;

    public DashboardService() {
        this(new MetricaDiariaDAO(), new RefeicaoDAO());
    }

    public DashboardService(MetricaDiariaDAO metricaDAO, RefeicaoDAO refeicaoDAO) {
        this.metricaDAO = metricaDAO;
        this.refeicaoDAO = refeicaoDAO;
    }

    public ConsumoDoDia carregar(LocalDate data) throws DAOException {
        Paciente paciente = Sessao.getInstancia().getUsuario(Paciente.class);
        int id = paciente.getId();

        // recalcula antes de ler: garante a métrica certa mesmo se algum registro anterior falhou no meio
        metricaDAO.recalcularDoDia(id, data);
        return new ConsumoDoDia(
                data,
                metricaDAO.compararComPrescricao(id, data),
                refeicaoDAO.resumirDia(id, data),
                refeicaoDAO.listarPorPacienteEData(id, data));
    }
}
