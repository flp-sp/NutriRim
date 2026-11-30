package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.TipoPrompt;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Modo de dúvidas: o paciente pergunta sobre a rotina alimentar e o Gemini responde em texto,
 * recebendo como contexto os dados do paciente, a métrica do dia e as últimas mensagens da conversa.
 */
public class ModoDuvida implements ModoChatbot {

    private static final String REGRAS = """
            Você é o assistente do NutriRim, um sistema acadêmico de acompanhamento de pacientes com \
            doença renal crônica. Responda dúvidas do paciente sobre a rotina alimentar dele.
            Regras:
            - Responda em português do Brasil, de forma curta e simples (no máximo 6 frases).
            - Use os dados do paciente abaixo, principalmente os limites da prescrição e o consumo de hoje.
            - Não mude a prescrição nem sugira remédios; para isso, oriente a falar com o nutricionista ou o médico.
            - Respeite as alergias e o que o paciente não consome.
            - Se a dúvida não for sobre alimentação ou saúde renal, diga que só pode ajudar com esses assuntos.
            - Em caso de sintoma grave, oriente procurar atendimento médico.
            """;

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MetricaDiariaDAO metricaDAO;

    public ModoDuvida() {
        this(new MetricaDiariaDAO());
    }

    public ModoDuvida(MetricaDiariaDAO metricaDAO) {
        this.metricaDAO = metricaDAO;
    }

    @Override
    public TipoPrompt tipo() {
        return TipoPrompt.DUVIDA;
    }

    @Override
    public String montarInstrucao(ContextoConversa contexto) throws DAOException {
        Paciente paciente = contexto.paciente();
        LocalDate hoje = LocalDate.now();
        metricaDAO.recalcularDoDia(paciente.getId(), hoje);
        List<ConsumoNutriente> consumo = metricaDAO.compararComPrescricao(paciente.getId(), hoje);

        return REGRAS + "\n" + dadosDoPaciente(paciente) + "\n" + consumoDeHoje(consumo)
                + "\n" + conversaAnterior(contexto.historico().listar());
    }

    @Override
    public boolean respostaEmJson() {
        return false;
    }

    // guarda a pergunta e a resposta na memória de quem perguntou e mostra a resposta como veio
    @Override
    public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo) {
        String resposta = textoModelo.strip();
        HistoricoConversa historico = contexto.historico();
        historico.adicionar(true, mensagemPaciente);
        historico.adicionar(false, resposta);
        return new RespostaChatbot(resposta, null);
    }

    static String dadosDoPaciente(Paciente p) {
        StringBuilder texto = new StringBuilder("Dados do paciente:\n");
        texto.append("- Nome: ").append(p.getNome()).append('\n');
        texto.append("- Idade: ").append(p.calcularIdade()).append(" anos; sexo: ").append(p.getSexo().getDescricao()).append('\n');
        texto.append("- Peso: ").append(numero(p.getPesoKg())).append(" kg; altura: ").append(numero(p.getAlturaCm()))
                .append(" cm; IMC: ").append(numero(p.calcularImc())).append('\n');
        texto.append("- Estágio da doença renal: ").append(p.getEstagioDoenca().getCodigo())
                .append("; tratamento: ").append(p.getModalidadeTratamento().getDescricao()).append('\n');
        texto.append("- Outras doenças: ").append(ouNaoInformado(p.getOutrasDoencas())).append('\n');
        texto.append("- Alergias e intolerâncias: ").append(ouNaoInformado(p.getAlergiaIntolerancia())).append('\n');
        texto.append("- Preferências e alimentos que não consome: ").append(ouNaoInformado(p.getPreferenciasAlimentares())).append('\n');
        texto.append("- Medicamentos: ").append(ouNaoInformado(p.getMedicamentos())).append('\n');
        texto.append("- Último exame (").append(p.getDataExame() == null ? "sem data" : DATA.format(p.getDataExame()))
                .append("): potássio ").append(numero(p.getPotassio())).append(" mEq/L, fósforo ")
                .append(numero(p.getFosforo())).append(" mg/dL, TFGe ").append(numero(p.getTfge())).append('\n');
        texto.append("- Limites diários da prescrição: proteína ").append(numero(p.getLimiteProteina())).append(" g, sódio ")
                .append(numero(p.getLimiteSodio())).append(" mg, potássio ").append(numero(p.getLimitePotassio()))
                .append(" mg, fósforo ").append(numero(p.getLimiteFosforo())).append(" mg, líquidos ")
                .append(p.temRestricaoHidrica() ? numero(p.getLimiteLiquidos()) + " mL" : "sem restrição").append('\n');
        return texto.toString();
    }

    static String consumoDeHoje(List<ConsumoNutriente> consumo) {
        if (consumo.isEmpty()) {
            return "Consumo de hoje: nenhuma refeição registrada.\n";
        }
        StringBuilder texto = new StringBuilder("Consumo de hoje (soma das refeições registradas):\n");
        for (ConsumoNutriente n : consumo) {
            texto.append("- ").append(n.nutriente()).append(": ").append(numero(n.consumido())).append(' ')
                    .append(n.unidade()).append(" de ").append(numero(n.limite())).append(' ').append(n.unidade())
                    .append(" (").append(Math.round(n.percentual())).append("% do limite)\n");
        }
        return texto.toString();
    }

    static String conversaAnterior(List<HistoricoConversa.Mensagem> mensagens) {
        if (mensagens.isEmpty()) {
            return "Conversa anterior: nenhuma.\n";
        }
        StringBuilder texto = new StringBuilder("Conversa anterior (mais antiga primeiro):\n");
        for (HistoricoConversa.Mensagem m : mensagens) {
            texto.append(m.doPaciente() ? "Paciente: " : "Assistente: ").append(m.texto()).append('\n');
        }
        return texto.toString();
    }

    private static String ouNaoInformado(String texto) {
        return texto == null || texto.isBlank() ? "não informado" : texto;
    }

    private static String numero(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
        formato.setMaximumFractionDigits(1);
        return formato.format(valor);
    }
}
