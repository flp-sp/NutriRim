package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.service.Sessao;

/**
 * Conversa do paciente logado com o Gemini, usando o modo (estratégia) escolhido.
 */
public class ChatbotService {

    private static final int TAMANHO_MAXIMO_MENSAGEM = 2000;

    private final GeminiClient cliente;

    public ChatbotService() {
        this(new GeminiClient());
    }

    public ChatbotService(GeminiClient cliente) {
        this.cliente = cliente;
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

        String resposta = cliente.gerar(modo.montarInstrucao(contexto), texto, modo.respostaEmJson());

        // o Gemini pode demorar; se o paciente saiu nesse meio tempo, a resposta é descartada.
        // Mesmo que a troca aconteça logo depois desta checagem, o modo usa o contexto capturado
        // no início (paciente e memória dele), nunca o usuário que estiver logado agora.
        if (!Sessao.getInstancia().isMesmoUsuario(contexto.paciente())) {
            throw new ChatbotException("A sessão mudou antes da resposta chegar. Nada foi registrado.");
        }
        return modo.tratarResposta(contexto, texto, resposta);
    }

    // lê o paciente e a memória dele de uma vez só, sem deixar um login acontecer no meio
    private static ContextoConversa capturarContexto() {
        Sessao sessao = Sessao.getInstancia();
        synchronized (sessao) {
            return new ContextoConversa(sessao.getUsuario(Paciente.class), sessao.getHistoricoConversa());
        }
    }
}
