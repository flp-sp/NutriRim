package br.com.nutririm.service.chatbot;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Últimas mensagens da conversa de dúvidas, guardadas só enquanto o paciente está logado.
 * Quando passa do limite, a mensagem mais antiga sai.
 */
public class HistoricoConversa {

    public static final int LIMITE_MENSAGENS = 5;

    /** Uma fala da conversa. */
    public record Mensagem(boolean doPaciente, String texto) {
    }

    private final Deque<Mensagem> mensagens = new ArrayDeque<>();

    public synchronized void adicionar(boolean doPaciente, String texto) {
        mensagens.addLast(new Mensagem(doPaciente, texto));
        while (mensagens.size() > LIMITE_MENSAGENS) {
            mensagens.removeFirst();
        }
    }

    // cópia, da mais antiga para a mais recente
    public synchronized List<Mensagem> listar() {
        return List.copyOf(mensagens);
    }

    public synchronized void limpar() {
        mensagens.clear();
    }
}
