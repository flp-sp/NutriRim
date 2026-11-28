package br.com.nutririm.controller;

import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.service.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller da barra-lateral-nutricionista.fxml (incluída nas telas do nutricionista).
 */
public class BarraLateralNutricionistaController {

    @FXML
    private Label nomeUsuario;
    @FXML
    private Label inicialUsuario;

    @FXML
    private void initialize() {
        String nome = Sessao.getInstancia().getUsuario(Nutricionista.class).getNome();
        nomeUsuario.setText(nome);
        inicialUsuario.setText(nome.substring(0, 1).toUpperCase());
    }
}
