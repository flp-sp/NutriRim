package br.com.nutririm.exception;

/** Falha na conversa com o Gemini. A mensagem é mostrada no chat. */
public class ChatbotException extends Exception {

    public ChatbotException(String mensagem) {
        super(mensagem);
    }

    public ChatbotException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
