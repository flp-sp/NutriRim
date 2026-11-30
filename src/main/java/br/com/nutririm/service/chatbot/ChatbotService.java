package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.PromptDAO;
import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Prompt;
import br.com.nutririm.service.Sessao;

import java.time.LocalDateTime;

/**
 * Conversa do paciente logado com o Gemini, usando o modo (estratégia) escolhido.
 * Também registra cada mensagem enviada à API na tabela prompt, para análise da equipe.
 */
public class ChatbotService {

    private static final int TAMANHO_MAXIMO_MENSAGEM = 2000;

    private final GeminiClient cliente;
    private final PromptDAO promptDAO;

    public ChatbotService() {
        this(new GeminiClient(), new PromptDAO());
    }

    public ChatbotService(GeminiClient cliente, PromptDAO promptDAO) {
        this.cliente = cliente;
        this.promptDAO = promptDAO;
    }

    public RespostaChatbot enviar(String mensagem, ModoChatbot modo)
            throws ValidacaoException, ChatbotException, DAOException {
        ContextoConversa contexto = capturarContexto();

        String texto = mensagem == null ? "" : mensagem.strip();
        if (texto.isEmpty()) {
            throw new ValidacaoException("Escreva uma mensagem.");
        }
        if (texto.length() > TAMANHO_MAXIMO_MENSAGEM) {
            throw new ValidacaoException("A mensagem pode ter no máximo " + TAMANHO_MAXIMO_MENSAGEM + " caracteres.");
        }

        LocalDateTime dataHora = LocalDateTime.now();
        String instrucao = modo.montarInstrucao(contexto);

        String resposta;
        try {
            resposta = cliente.gerar(instrucao, texto, modo.respostaEmJson());
        } catch (ChatbotException e) {
            // a mensagem chegou a ser enviada à API, mas não houve resposta do modelo
            registrarPrompt(contexto, modo, texto, dataHora, null);
            throw e;
        }

        // o Gemini pode demorar; se o paciente saiu nesse meio tempo, a resposta é descartada.
        // Mesmo que a troca aconteça logo depois desta checagem, o modo usa o contexto capturado
        // no início (paciente e memória dele), nunca o usuário que estiver logado agora.
        if (!Sessao.getInstancia().isMesmoUsuario(contexto.paciente())) {
            throw new ChatbotException("A sessão mudou antes da resposta chegar. Nada foi registrado.");
        }

        RespostaChatbot resultado;
        try {
            resultado = modo.tratarResposta(contexto, texto, resposta);
        } catch (ChatbotException | ValidacaoException | DAOException e) {
            // a API respondeu, mas a resposta não pôde ser aproveitada
            registrarPrompt(contexto, modo, texto, dataHora, null);
            throw e;
        }
        registrarPrompt(contexto, modo, texto, dataHora, resultado.texto());
        return resultado;
    }

    // grava o prompt sem interromper o chat: a persistência serve só para análise da equipe
    private void registrarPrompt(ContextoConversa contexto, ModoChatbot modo, String mensagem,
                                 LocalDateTime dataHora, String respostaModelo) {
        try {
            promptDAO.salvar(new Prompt(contexto.paciente().getId(), dataHora, modo.tipo(),
                    mensagem, respostaModelo));
        } catch (DAOException e) {
            // decisão da especificação: falha ao salvar o prompt não pode afetar o paciente
        }
    }

    // lê o paciente e a memória dele de uma vez só, sem deixar um login acontecer no meio
    private static ContextoConversa capturarContexto() {
        Sessao sessao = Sessao.getInstancia();
        synchronized (sessao) {
            return new ContextoConversa(sessao.getUsuario(Paciente.class), sessao.getHistoricoConversa());
        }
    }
}
