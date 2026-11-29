package br.com.nutririm.service.chatbot;

import br.com.nutririm.config.Ambiente;
import br.com.nutririm.exception.ChatbotException;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Chamada à API do Gemini (generateContent). A chave fica no .env (GEMINI_API_KEY).
 */
public class GeminiClient {

    private static final String URL_PADRAO = "https://generativelanguage.googleapis.com/v1beta";
    private static final String MODELO_PADRAO = "gemini-flash-lite-latest";
    private static final Duration TEMPO_CONEXAO = Duration.ofSeconds(10);
    private static final Duration TEMPO_RESPOSTA = Duration.ofSeconds(60);

    /** Status HTTP e corpo devolvidos pela API. */
    protected record RespostaHttp(int status, String corpo) {
    }

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TEMPO_CONEXAO).build();

    // envia a instrução do sistema e a mensagem do paciente; devolve o texto gerado pelo modelo
    public String gerar(String instrucao, String mensagem, boolean respostaEmJson) throws ChatbotException {
        RespostaHttp resposta = enviar(montarCorpo(instrucao, mensagem, respostaEmJson));
        if (resposta.status() != 200) {
            throw new ChatbotException(mensagemDeErro(resposta.status()));
        }
        return extrairTexto(resposta.corpo());
    }

    // monta o JSON da requisição no formato da API do Gemini
    static String montarCorpo(String instrucao, String mensagem, boolean respostaEmJson) {
        JsonObject corpo = new JsonObject();

        JsonObject sistema = new JsonObject();
        sistema.add("parts", partes(instrucao));
        corpo.add("systemInstruction", sistema);

        JsonObject conteudo = new JsonObject();
        conteudo.addProperty("role", "user");
        conteudo.add("parts", partes(mensagem));
        JsonArray conteudos = new JsonArray();
        conteudos.add(conteudo);
        corpo.add("contents", conteudos);

        if (respostaEmJson) {
            JsonObject configuracao = new JsonObject();
            configuracao.addProperty("responseMimeType", "application/json");
            corpo.add("generationConfig", configuracao);
        }
        return corpo.toString();
    }

    private static JsonArray partes(String texto) {
        JsonObject parte = new JsonObject();
        parte.addProperty("text", texto);
        JsonArray partes = new JsonArray();
        partes.add(parte);
        return partes;
    }

    // pega o texto de candidates[0].content.parts
    static String extrairTexto(String corpoResposta) throws ChatbotException {
        try {
            JsonObject raiz = JsonParser.parseString(corpoResposta).getAsJsonObject();
            JsonArray candidatos = raiz.getAsJsonArray("candidates");
            if (candidatos == null || candidatos.isEmpty()) {
                throw new ChatbotException("O Gemini não respondeu a essa mensagem. Tente escrever de outro jeito.");
            }
            JsonObject conteudo = candidatos.get(0).getAsJsonObject().getAsJsonObject("content");
            if (conteudo == null || conteudo.getAsJsonArray("parts") == null) {
                throw new ChatbotException("O Gemini não respondeu a essa mensagem. Tente escrever de outro jeito.");
            }
            StringBuilder texto = new StringBuilder();
            for (JsonElement parte : conteudo.getAsJsonArray("parts")) {
                JsonElement campoTexto = parte.getAsJsonObject().get("text");
                if (campoTexto != null) {
                    texto.append(campoTexto.getAsString());
                }
            }
            if (texto.isEmpty()) {
                throw new ChatbotException("O Gemini devolveu uma resposta vazia. Tente de novo.");
            }
            return texto.toString();
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            throw new ChatbotException("A resposta do Gemini veio em um formato inesperado.", e);
        }
    }

    static String mensagemDeErro(int status) {
        return switch (status) {
            case 400 -> "O Gemini recusou a requisição. Confira a chave GEMINI_API_KEY no arquivo .env.";
            case 401, 403 -> "A chave do Gemini não tem permissão. Confira a GEMINI_API_KEY no arquivo .env.";
            case 404 -> "Modelo do Gemini não encontrado. Confira a GEMINI_MODEL no arquivo .env.";
            case 429 -> "O limite gratuito do Gemini foi atingido. Espere um pouco e tente de novo.";
            default -> status >= 500
                    ? "O Gemini está indisponível no momento. Tente de novo em instantes."
                    : "O Gemini devolveu um erro (" + status + ").";
        };
    }

    // faz a chamada HTTP; separado para poder ser trocado nos testes
    protected RespostaHttp enviar(String corpo) throws ChatbotException {
        String chave = Ambiente.obter("GEMINI_API_KEY");
        String modelo = Ambiente.obter("GEMINI_MODEL", MODELO_PADRAO);
        String urlBase = Ambiente.obter("GEMINI_URL_BASE", URL_PADRAO);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(urlBase + "/models/" + modelo + ":generateContent"))
                .timeout(TEMPO_RESPOSTA)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", chave)
                .POST(HttpRequest.BodyPublishers.ofString(corpo, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new RespostaHttp(resposta.statusCode(), resposta.body());
        } catch (IOException e) {
            throw new ChatbotException("Não foi possível falar com o Gemini. Verifique a internet.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ChatbotException("A conversa com o Gemini foi interrompida.", e);
        }
    }
}
