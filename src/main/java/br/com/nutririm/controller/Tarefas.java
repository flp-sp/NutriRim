package br.com.nutririm.controller;

import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.ConfiguracaoException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Roda acessos ao banco fora da thread da tela, para a janela não travar enquanto espera o Neon.
 */
final class Tarefas {

    private Tarefas() {
    }

    // executa a ação em segundo plano; quando termina, chama sucesso ou erro já na thread da tela
    static <T> void executar(Callable<T> acao, Consumer<T> sucesso, Consumer<Throwable> erro) {
        Task<T> tarefa = new Task<>() {
            @Override
            protected T call() throws Exception {
                return acao.call();
            }
        };
        tarefa.setOnSucceeded(evento -> sucesso.accept(tarefa.getValue()));
        tarefa.setOnFailed(evento -> erro.accept(tarefa.getException()));

        Thread thread = new Thread(tarefa, "nutririm-tarefa");
        thread.setDaemon(true);
        thread.start();
    }

    // texto que aparece para o usuário em cada tipo de erro
    static String mensagem(Throwable erro) {
        if (erro instanceof ValidacaoException || erro instanceof ConfiguracaoException
                || erro instanceof ChatbotException) {
            return erro.getMessage();
        }
        erro.printStackTrace();
        if (erro instanceof DAOException) {
            return "Não foi possível acessar o banco de dados. Verifique a conexão e tente de novo.";
        }
        return "Ocorreu um erro inesperado. Tente de novo.";
    }
}
