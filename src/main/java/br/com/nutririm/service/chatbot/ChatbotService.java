package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Usuario;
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
        Paciente paciente = Sessao.getInstancia().getUsuario(Paciente.class);

        String texto = mensagem == null ? "" : mensagem.strip();
        if (texto.isEmpty()) {
            throw new ValidacaoException("Escreva uma mensagem.");
        }
        if (texto.length() > TAMANHO_MAXIMO_MENSAGEM) {
            throw new ValidacaoException("A mensagem pode ter no máximo " + TAMANHO_MAXIMO_MENSAGEM + " caracteres.");
        }

        String resposta = cliente.gerar(modo.montarInstrucao(paciente), texto, modo.respostaEmJson());

        // o Gemini pode demorar; se outro usuário entrou nesse meio tempo, a resposta não pode
        // virar refeição nem memória da conversa dele
        if (!aindaLogado(paciente)) {
            throw new ChatbotException("A sessão mudou antes da resposta chegar. Nada foi registrado.");
        }
        return modo.tratarResposta(texto, resposta);
    }

    private static boolean aindaLogado(Paciente paciente) {
        Usuario atual = Sessao.getInstancia().getUsuario();
        return atual instanceof Paciente logado && logado.getId() == paciente.getId();
    }
}
