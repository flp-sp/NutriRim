package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.TipoPrompt;

/**
 * Modo de conversa do chatbot (padrão Strategy). Cada modo decide o que pedir ao Gemini
 * e o que fazer com a resposta; o ChatbotService não precisa saber qual modo está ativo.
 */
public interface ModoChatbot {

    // tipo gravado na tabela prompt ('R' para refeição, 'D' para dúvida)
    TipoPrompt tipo();

    // instrução de sistema enviada ao Gemini
    String montarInstrucao(ContextoConversa contexto) throws DAOException;

    // true quando a resposta do Gemini precisa vir em JSON
    boolean respostaEmJson();

    // trata o texto devolvido pelo Gemini e monta o que será mostrado no chat
    RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo)
            throws ChatbotException, ValidacaoException, DAOException;
}
