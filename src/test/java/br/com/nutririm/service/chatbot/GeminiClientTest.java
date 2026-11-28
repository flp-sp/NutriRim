package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ChatbotException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeminiClientTest {

    // cliente que não acessa a internet: devolve sempre a mesma resposta
    private static GeminiClient clienteFalso(int status, String corpo) {
        return new GeminiClient() {
            @Override
            protected RespostaHttp enviar(String requisicao) {
                return new RespostaHttp(status, corpo);
            }
        };
    }

    private static final String RESPOSTA_OK = """
            {"candidates": [{"content": {"role": "model", "parts": [{"text": "{\\"descricao\\": \\"Arroz\\"}"}]}}]}""";

    @Test
    void corpoTemInstrucaoMensagemEFormatoJson() {
        JsonObject corpo = JsonParser.parseString(GeminiClient.montarCorpo("instrução", "comi arroz", true))
                .getAsJsonObject();

        assertEquals("instrução", corpo.getAsJsonObject("systemInstruction").getAsJsonArray("parts")
                .get(0).getAsJsonObject().get("text").getAsString());
        assertEquals("comi arroz", corpo.getAsJsonArray("contents").get(0).getAsJsonObject()
                .getAsJsonArray("parts").get(0).getAsJsonObject().get("text").getAsString());
        assertEquals("application/json", corpo.getAsJsonObject("generationConfig")
                .get("responseMimeType").getAsString());
    }

    @Test
    void corpoSemJsonNaoPedeFormato() {
        JsonObject corpo = JsonParser.parseString(GeminiClient.montarCorpo("i", "m", false)).getAsJsonObject();
        assertFalse(corpo.has("generationConfig"));
    }

    @Test
    void textoComAspasEQuebraDeLinhaViraJsonValido() {
        String corpo = GeminiClient.montarCorpo("i", "comi \"pão\"\ne café", false);
        assertTrue(corpo.contains("comi \\\"pão\\\"\\ne café"));
    }

    @Test
    void extraiOTextoDaResposta() throws Exception {
        assertEquals("{\"descricao\": \"Arroz\"}", clienteFalso(200, RESPOSTA_OK).gerar("i", "m", true));
    }

    @Test
    void respostaSemCandidatosDaErroClaro() {
        ChatbotException erro = assertThrows(ChatbotException.class,
                () -> clienteFalso(200, "{\"promptFeedback\": {\"blockReason\": \"SAFETY\"}}").gerar("i", "m", true));
        assertTrue(erro.getMessage().contains("não respondeu"));
    }

    @Test
    void respostaQueNaoEhJsonDaErro() {
        assertThrows(ChatbotException.class, () -> clienteFalso(200, "<html>erro</html>").gerar("i", "m", true));
    }

    @Test
    void limiteGratuitoAtingido() {
        ChatbotException erro = assertThrows(ChatbotException.class, () -> clienteFalso(429, "{}").gerar("i", "m", true));
        assertTrue(erro.getMessage().contains("limite gratuito"));
    }

    @Test
    void mensagensDeErroPorStatus() {
        assertTrue(GeminiClient.mensagemDeErro(400).contains("GEMINI_API_KEY"));
        assertTrue(GeminiClient.mensagemDeErro(403).contains("permissão"));
        assertTrue(GeminiClient.mensagemDeErro(404).contains("GEMINI_MODEL"));
        assertTrue(GeminiClient.mensagemDeErro(503).contains("indisponível"));
    }
}
