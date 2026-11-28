package br.com.nutririm;

/**
 * Ponto de entrada para rodar pela IDE.
 * Uma classe que não estende {@link javafx.application.Application} evita o erro
 * "JavaFX runtime components are missing" quando o JavaFX está no classpath.
 * Pelo Maven, use {@code mvn javafx:run}.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
