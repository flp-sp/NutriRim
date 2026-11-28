package br.com.nutririm.service.chatbot;

import br.com.nutririm.model.Refeicao;

/**
 * O que aparece no chat depois de uma mensagem.
 *
 * @param texto    texto mostrado ao paciente
 * @param refeicao refeição registrada, ou null quando a mensagem não gerou registro
 */
public record RespostaChatbot(String texto, Refeicao refeicao) {
}
