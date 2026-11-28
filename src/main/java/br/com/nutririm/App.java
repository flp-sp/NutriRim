package br.com.nutririm;

import atlantafx.base.theme.PrimerLight;
import br.com.nutririm.config.ConexaoBD;
import br.com.nutririm.controller.Navegador;
import br.com.nutririm.controller.Tela;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

/**
 * Classe principal do JavaFX. Abre a janela com a tela de login.
 */
public class App extends Application {

    private static final String TITULO = "NutriRim";
    private static final double LARGURA_INICIAL = 1100;
    private static final double ALTURA_INICIAL = 700;
    private static final double LARGURA_MINIMA = 900;
    private static final double ALTURA_MINIMA = 600;

    @Override
    public void start(Stage palco) {
        // tema do AtlantaFX, as cores do sistema ficam no nutririm.css
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Parent raiz = Navegador.carregar(Tela.LOGIN).getRoot();
        Scene cena = new Scene(raiz, LARGURA_INICIAL, ALTURA_INICIAL);
        cena.getStylesheets().add(recurso("css/nutririm.css").toExternalForm());
        Navegador.iniciar(cena);

        palco.setTitle(TITULO);
        palco.setMinWidth(LARGURA_MINIMA);
        palco.setMinHeight(ALTURA_MINIMA);
        palco.setScene(cena);
        palco.show();
    }

    @Override
    public void stop() {
        ConexaoBD.encerrar();
    }

    // Busca arquivos em src/main/resources/br/com/nutririm
    private static URL recurso(String caminho) {
        return Objects.requireNonNull(App.class.getResource(caminho), "Recurso não encontrado: " + caminho);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
