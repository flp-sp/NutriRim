package br.com.nutririm.controller;

import br.com.nutririm.service.AutenticacaoService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller da tela cadastro-nutricionista.fxml.
 */
public class CadastroNutricionistaController {

    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private Label mensagemErro;
    @FXML
    private Button botaoCriar;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void criarConta() {
        String nome = campoNome.getText();
        String email = campoEmail.getText();
        String senha = campoSenha.getText();

        mensagemErro.setVisible(false);
        mensagemErro.setManaged(false);
        botaoCriar.setDisable(true);
        Tarefas.executar(
                () -> autenticacao.cadastrarNutricionista(nome, email, senha),
                nutricionista -> {
                    // depois de criar a conta, volta para o login com o e-mail preenchido
                    LoginController login = Navegador.irPara(Tela.LOGIN);
                    login.contaCriada(nutricionista.getEmail());
                },
                erro -> {
                    mensagemErro.setText(Tarefas.mensagem(erro));
                    mensagemErro.setVisible(true);
                    mensagemErro.setManaged(true);
                    botaoCriar.setDisable(false);
                });
    }

    @FXML
    private void voltarParaLogin() {
        Navegador.irPara(Tela.LOGIN);
    }
}
