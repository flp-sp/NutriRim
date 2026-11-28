package br.com.nutririm.service;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Registro das refeições do paciente logado.
 */
public class RefeicaoService {

    private static final int TAMANHO_MAXIMO_DESCRICAO = 300;   // coluna descricao
    private static final double VALOR_MAXIMO = 999999.99;      // colunas NUMERIC(8, 2)

    private final RefeicaoDAO refeicaoDAO;
    private final MetricaDiariaDAO metricaDAO;

    public RefeicaoService() {
        this(new RefeicaoDAO(), new MetricaDiariaDAO());
    }

    public RefeicaoService(RefeicaoDAO refeicaoDAO, MetricaDiariaDAO metricaDAO) {
        this.refeicaoDAO = refeicaoDAO;
        this.metricaDAO = metricaDAO;
    }

    // registra para o paciente logado
    public Refeicao registrar(Refeicao refeicao) throws ValidacaoException, DAOException {
        return registrar(refeicao, Sessao.getInstancia().getUsuario(Paciente.class));
    }

    // registra para o paciente informado (o chatbot passa o paciente que fez a pergunta);
    // o id do paciente nunca vem da resposta do modelo
    public Refeicao registrar(Refeicao refeicao, Paciente paciente) throws ValidacaoException, DAOException {
        if (paciente == null) {
            throw new IllegalStateException("Nenhum Paciente informado");
        }

        String descricao = refeicao.getDescricao() == null ? "" : refeicao.getDescricao().strip();
        if (descricao.isEmpty()) {
            throw new ValidacaoException("A refeição precisa de uma descrição.");
        }
        if (descricao.length() > TAMANHO_MAXIMO_DESCRICAO) {
            descricao = descricao.substring(0, TAMANHO_MAXIMO_DESCRICAO);
        }
        validarValor(refeicao.getCalorias(), "calorias");
        validarValor(refeicao.getProteina(), "proteína");
        validarValor(refeicao.getSodio(), "sódio");
        validarValor(refeicao.getPotassio(), "potássio");
        validarValor(refeicao.getFosforo(), "fósforo");

        refeicao.setDescricao(descricao);
        refeicao.setIdPaciente(paciente.getId());
        if (refeicao.getDataHora() == null) {
            refeicao.setDataHora(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }
        refeicaoDAO.salvar(refeicao);
        // a métrica do dia é a soma das refeições; recalcular aqui mantém o dashboard em dia
        try {
            metricaDAO.recalcularDoDia(paciente.getId(), refeicao.getDataHora().toLocalDate());
        } catch (DAOException e) {
            // a refeição já foi salva; avisar erro aqui faria o paciente registrar de novo.
            // A métrica é recalculada outra vez quando o dashboard é aberto.
            System.err.println("Refeição salva, mas a métrica do dia não foi recalculada: " + e.getMessage());
        }
        return refeicao;
    }

    private static void validarValor(double valor, String nome) throws ValidacaoException {
        if (!Double.isFinite(valor) || valor < 0 || valor > VALOR_MAXIMO) {
            throw new ValidacaoException("Valor de " + nome + " inválido na resposta.");
        }
    }
}
