package br.com.nutririm;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Aplicação JavaFX do NutriRim.
 * Aplica o tema, carrega a tela inicial (login) e abre a janela principal.
 */
public class App extends Application {

    private static final String TITULO = "NutriRim";
    private static final double LARGURA_INICIAL = 1100;
    private static final double ALTURA_INICIAL = 700;
    private static final double LARGURA_MINIMA = 900;
    private static final double ALTURA_MINIMA = 600;

    @Override
    public void start(Stage palco) throws IOException {
        // Tema base do AtlantaFX; as cores do NutriRim ficam em css/nutririm.css
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Parent raiz = FXMLLoader.load(recurso("view/login.fxml"));
        Scene cena = new Scene(raiz, LARGURA_INICIAL, ALTURA_INICIAL);
        cena.getStylesheets().add(recurso("css/nutririm.css").toExternalForm());

        palco.setTitle(TITULO);
        palco.setMinWidth(LARGURA_MINIMA);
        palco.setMinHeight(ALTURA_MINIMA);
        palco.setScene(cena);
        palco.show();
    }

    /**
     * Localiza um arquivo em src/main/resources/br/com/nutririm.
     * Falha logo na abertura se o arquivo não existir, em vez de gerar um erro confuso depois.
     */
    private static URL recurso(String caminho) {
        return Objects.requireNonNull(App.class.getResource(caminho), "Recurso não encontrado: " + caminho);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
