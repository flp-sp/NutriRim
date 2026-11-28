package br.com.nutririm.controller;

import br.com.nutririm.service.AutenticacaoService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;

/**
 * Controller da tela login.fxml. O mesmo formulário serve para paciente (login gerado)
 * e nutricionista (e-mail).
 */
public class LoginController {

    @FXML
    private ToggleGroup grupoPerfil;
    @FXML
    private ToggleButton opcaoPaciente;
    @FXML
    private ToggleButton opcaoNutricionista;
    @FXML
    private Label subtitulo;
    @FXML
    private Label rotuloIdentificador;
    @FXML
    private TextField campoIdentificador;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private Label mensagem;
    @FXML
    private Button botaoEntrar;
    @FXML
    private HBox linkCadastro;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void initialize() {
        // não deixa o grupo ficar sem opção marcada (clicar na opção já marcada desmarcaria)
        grupoPerfil.selectedToggleProperty().addListener((obs, antes, depois) -> {
            if (depois == null) {
                grupoPerfil.selectToggle(antes);
            } else {
                atualizarPerfil();
            }
        });
        atualizarPerfil();
    }

    private boolean isPaciente() {
        return opcaoPaciente.isSelected();
    }

    // troca os textos do formulário conforme o tipo de usuário
    private void atualizarPerfil() {
        boolean paciente = isPaciente();
        subtitulo.setText(paciente
                ? "Use o login e a senha que você recebeu do seu nutricionista."
                : "Acesse com seu e-mail e senha.");
        rotuloIdentificador.setText(paciente ? "Login" : "E-mail");
        campoIdentificador.setPromptText(paciente ? "Ex.: AlbertoSantos" : "seu@email.com");
        // só o nutricionista cria conta; o paciente é cadastrado pelo nutricionista
        linkCadastro.setVisible(!paciente);
        linkCadastro.setManaged(!paciente);
        esconderMensagem();
    }

    @FXML
    private void entrar() {
        String identificador = campoIdentificador.getText();
        String senha = campoSenha.getText();

        esconderMensagem();
        botaoEntrar.setDisable(true);
        if (isPaciente()) {
            Tarefas.executar(
                    () -> autenticacao.entrarPaciente(identificador, senha),
                    paciente -> Navegador.irPara(Tela.PAINEL_PACIENTE),
                    this::falhaNoLogin);
        } else {
            Tarefas.executar(
                    () -> autenticacao.entrarNutricionista(identificador, senha),
                    nutricionista -> Navegador.irPara(Tela.PAINEL_NUTRICIONISTA),
                    this::falhaNoLogin);
        }
    }

    private void falhaNoLogin(Throwable erro) {
        mostrarErro(Tarefas.mensagem(erro));
        botaoEntrar.setDisable(false);
    }

    @FXML
    private void abrirCadastro() {
        Navegador.irPara(Tela.CADASTRO_NUTRICIONISTA);
    }

    // chamado pela tela de cadastro depois de criar a conta
    public void contaCriada(String email) {
        opcaoNutricionista.setSelected(true);
        campoIdentificador.setText(email);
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
