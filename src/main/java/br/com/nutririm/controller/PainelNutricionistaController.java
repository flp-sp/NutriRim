package br.com.nutririm.controller;

import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.service.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller da tela painel-nutricionista.fxml.
 */
public class PainelNutricionistaController {

    @FXML
    private Label saudacao;
    @FXML
    private Label nomeUsuario;
    @FXML
    private Label inicialUsuario;

    @FXML
    private void initialize() {
        Nutricionista nutricionista = Sessao.getInstancia().getUsuario(Nutricionista.class);
        String nome = nutricionista.getNome();

        saudacao.setText("Olá, " + nome);
        nomeUsuario.setText(nome);
        inicialUsuario.setText(nome.substring(0, 1).toUpperCase());
    }
}
