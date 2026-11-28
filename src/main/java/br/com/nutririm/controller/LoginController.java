package br.com.nutririm.controller;

import br.com.nutririm.service.AutenticacaoService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller da tela login.fxml.
 */
public class LoginController {

    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private Label mensagem;
    @FXML
    private Button botaoEntrar;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void entrar() {
        String email = campoEmail.getText();
        String senha = campoSenha.getText();

        esconderMensagem();
        botaoEntrar.setDisable(true);
        Tarefas.executar(
                () -> autenticacao.entrarNutricionista(email, senha),
                nutricionista -> Navegador.irPara(Tela.PAINEL_NUTRICIONISTA),
                erro -> {
                    mostrarErro(Tarefas.mensagem(erro));
                    botaoEntrar.setDisable(false);
                });
    }

    @FXML
    private void abrirCadastro() {
        Navegador.irPara(Tela.CADASTRO_NUTRICIONISTA);
    }

    // chamado pela tela de cadastro depois de criar a conta
    public void contaCriada(String email) {
        campoEmail.setText(email);
        mostrarSucesso("Conta criada. Entre com seu e-mail e senha.");
        campoSenha.requestFocus();
    }

    private void mostrarErro(String texto) {
        mensagem.getStyleClass().setAll("label", "mensagem-erro");
        mensagem.setText(texto);
        mensagem.setVisible(true);
        mensagem.setManaged(true);
    }

    private void mostrarSucesso(String texto) {
        mensagem.getStyleClass().setAll("label", "mensagem-sucesso");
        mensagem.setText(texto);
        mensagem.setVisible(true);
        mensagem.setManaged(true);
    }

    private void esconderMensagem() {
        mensagem.setVisible(false);
        mensagem.setManaged(false);
    }
}
