package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.TipoPrompt;
import br.com.nutririm.service.RefeicaoService;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Modo de registro: o paciente descreve a refeição, o Gemini devolve os nutrientes em JSON
 * e o sistema salva a refeição para o paciente logado.
 */
public class ModoRegistroRefeicao implements ModoChatbot {

    private static final String INSTRUCAO = """
            Você é o assistente do NutriRim, um sistema acadêmico de acompanhamento de pacientes com \
            doença renal crônica. O paciente vai descrever uma refeição que consumiu.
            Estime os valores nutricionais da refeição inteira e responda APENAS com um objeto JSON, \
            sem nenhum texto antes ou depois, exatamente neste formato:
            {"descricao": "Arroz branco, frango grelhado e salada de alface", "calorias": 520.0, \
            "proteina": 32.5, "sodio": 480.0, "potassio": 610.0, "fosforo": 340.0}
            Unidades: calorias em kcal, proteina em gramas, sodio, potassio e fosforo em miligramas.
            Use ponto como separador decimal. Em "descricao", resuma os alimentos e as quantidades \
            em até 300 caracteres.
            Se a mensagem não descrever uma refeição, responda com "descricao" vazia e todos os valores 0.""";

    private static final String[] CAMPOS_NUMERICOS = {"calorias", "proteina", "sodio", "potassio", "fosforo"};

    private final RefeicaoService refeicaoService;

    public ModoRegistroRefeicao() {
        this(new RefeicaoService());
    }

    public ModoRegistroRefeicao(RefeicaoService refeicaoService) {
        this.refeicaoService = refeicaoService;
    }

    @Override
    public TipoPrompt tipo() {
        return TipoPrompt.REFEICAO;
    }

    @Override
    public String montarInstrucao(ContextoConversa contexto) {
        return INSTRUCAO;
    }

    @Override
    public boolean respostaEmJson() {
        return true;
    }

    @Override
    public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo)
            throws ChatbotException, ValidacaoException, DAOException {
        Refeicao refeicao = refeicaoService.registrar(interpretar(textoModelo), contexto.paciente());
        return new RespostaChatbot(resumo(refeicao), refeicao);
    }

    // converte o JSON do Gemini em uma Refeicao (ainda sem paciente e sem data)
    Refeicao interpretar(String textoModelo) throws ChatbotException {
        JsonObject json;
        try {
            json = JsonParser.parseString(tirarCercaDeCodigo(textoModelo)).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw formatoInesperado(e);
        }

        double[] valores = new double[CAMPOS_NUMERICOS.length];
        try {
            for (int i = 0; i < CAMPOS_NUMERICOS.length; i++) {
                JsonElement campo = json.get(CAMPOS_NUMERICOS[i]);
                if (campo == null || !campo.isJsonPrimitive() || !campo.getAsJsonPrimitive().isNumber()) {
                    throw formatoInesperado(null);
                }
                valores[i] = campo.getAsDouble();
            }
        } catch (NumberFormatException e) {
            throw formatoInesperado(e);
        }

        JsonElement campoDescricao = json.get("descricao");
        String descricao = "";
        if (campoDescricao != null && !campoDescricao.isJsonNull()) {
            if (!campoDescricao.isJsonPrimitive() || !campoDescricao.getAsJsonPrimitive().isString()) {
                throw formatoInesperado(null);
            }
            descricao = campoDescricao.getAsString().strip();
        }
        boolean tudoZerado = true;
        for (double valor : valores) {
            tudoZerado &= valor == 0;
        }
        if (descricao.isEmpty() || tudoZerado) {
            throw new ChatbotException("Não identifiquei uma refeição na sua mensagem. "
                    + "Descreva o que você comeu, por exemplo: arroz, feijão e um filé de frango grelhado.");
        }
        return new Refeicao(descricao, valores[0], valores[1], valores[2], valores[3], valores[4]);
    }

    // às vezes o modelo devolve o JSON dentro de ```json ... ```
    private static String tirarCercaDeCodigo(String texto) {
        String limpo = texto == null ? "" : texto.strip();
        if (limpo.startsWith("```")) {
            int inicio = limpo.indexOf('\n');
            int fim = limpo.lastIndexOf("```");
            if (inicio >= 0 && fim > inicio) {
                limpo = limpo.substring(inicio + 1, fim).strip();
            }
        }
        return limpo;
    }

    private static ChatbotException formatoInesperado(Exception causa) {
        return new ChatbotException("A resposta do Gemini veio fora do formato esperado. Tente de novo.", causa);
    }

    // texto mostrado no chat depois de salvar
    static String resumo(Refeicao r) {
        NumberFormat numero = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
        numero.setMaximumFractionDigits(1);
        return "Refeição registrada: " + r.getDescricao() + "\n"
                + "Calorias: " + numero.format(r.getCalorias()) + " kcal\n"
                + "Proteína: " + numero.format(r.getProteina()) + " g\n"
                + "Sódio: " + numero.format(r.getSodio()) + " mg\n"
                + "Potássio: " + numero.format(r.getPotassio()) + " mg\n"
                + "Fósforo: " + numero.format(r.getFosforo()) + " mg";
    }
}
