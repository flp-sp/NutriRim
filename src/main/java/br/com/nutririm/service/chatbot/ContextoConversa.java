package br.com.nutririm.service.chatbot;

import br.com.nutririm.model.Paciente;

/**
 * Paciente e memória da conversa capturados no momento em que a mensagem foi enviada.
 * Tudo o que acontece depois da resposta do Gemini usa este contexto, e não a sessão atual,
 * para que uma troca de usuário no meio do caminho não misture dados de pacientes.
 */
public record ContextoConversa(Paciente paciente, HistoricoConversa historico) {
}
