package br.com.nutririm.controller;

import br.com.nutririm.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

/**
 * Troca a tela mostrada na janela. A cena é sempre a mesma, só o conteúdo muda.
 */
public final class Navegador {

    private static Scene cena;
    private static Tela telaAtual;

    private Navegador() {
    }

    public static void iniciar(Scene cenaPrincipal) {
        cena = cenaPrincipal;
    }

    // tela que está aberta (ou sendo carregada); usada para destacar o item no menu lateral
    public static Tela getTelaAtual() {
        return telaAtual;
    }

    // carrega o FXML da tela (usado também para montar a primeira tela)
    public static FXMLLoader carregar(Tela tela) {
        telaAtual = tela;
        URL arquivo = App.class.getResource("view/" + tela.getArquivo());
        if (arquivo == null) {
            throw new IllegalStateException("Tela não encontrada: " + tela.getArquivo());
        }
        FXMLLoader loader = new FXMLLoader(arquivo);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao abrir a tela " + tela.getArquivo(), e);
        }
        return loader;
    }

    // mostra a tela e devolve o controller dela, caso seja preciso passar algum dado
    public static <C> C irPara(Tela tela) {
        FXMLLoader loader = carregar(tela);
        cena.setRoot(loader.<Parent>getRoot());
        return loader.getController();
    }
}
