package br.com.nutririm.controller;

import br.com.nutririm.model.Usuario;
import br.com.nutririm.service.AutenticacaoService;
import br.com.nutririm.service.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller da barra-lateral.fxml. Mostra quem está logado (nutricionista ou paciente) e o botão de sair.
 */
public class BarraLateralController {

    @FXML
    private Label etiquetaArea;
    @FXML
    private Label nomeUsuario;
    @FXML
    private Label papelUsuario;
    @FXML
    private Label inicialUsuario;

    @FXML
    private void initialize() {
        Usuario usuario = Sessao.getInstancia().getUsuario();
        String nome = usuario.getNome();
        String papel = usuario.getDescricaoPapel();

        etiquetaArea.setText("Área do " + papel.toLowerCase());
        nomeUsuario.setText(nome);
        papelUsuario.setText(papel);
        inicialUsuario.setText(nome.substring(0, 1).toUpperCase());
    }

    @FXML
    private void sair() {
        new AutenticacaoService().sair();
        Navegador.irPara(Tela.LOGIN);
    }
}
