package br.com.nutririm.controller;

import br.com.nutririm.model.Paciente;
import br.com.nutririm.service.Sessao;
import br.com.nutririm.service.chatbot.ChatbotService;
import br.com.nutririm.service.chatbot.ModoChatbot;
import br.com.nutririm.service.chatbot.ModoRegistroRefeicao;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller da tela chatbot.fxml.
 */
public class ChatbotController {

    private static final double LARGURA_MAXIMA_BALAO = 560;

    @FXML
    private ScrollPane rolagemMensagens;
    @FXML
    private VBox mensagens;
    @FXML
    private TextArea campoMensagem;
    @FXML
    private Button botaoEnviar;

    private final ChatbotService chatbot = new ChatbotService();
    private final ModoChatbot modo = new ModoRegistroRefeicao();

    @FXML
    private void initialize() {
        String primeiroNome = Sessao.getInstancia().getUsuario(Paciente.class).getNome().split(" ")[0];
        adicionarBalao("Olá, " + primeiroNome + "! Me conte o que você comeu e as quantidades. "
                + "Eu estimo os nutrientes e registro a refeição para você.", false);

        // Enter envia; Shift+Enter quebra a linha
        campoMensagem.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ENTER && !evento.isShiftDown()) {
                evento.consume();
                enviar();
            }
        });
        // a conversa sempre rola até a última mensagem
        mensagens.heightProperty().addListener((obs, antes, depois) -> rolagemMensagens.setVvalue(1.0));
    }

    @FXML
    private void enviar() {
        String texto = campoMensagem.getText();
        if (texto == null || texto.isBlank() || botaoEnviar.isDisabled()) {
            return;
        }

        adicionarBalao(texto.strip(), true);
        campoMensagem.clear();
        Label aguardando = adicionarBalao("Analisando a refeição...", false);
        botaoEnviar.setDisable(true);

        Tarefas.executar(
                () -> chatbot.enviar(texto, modo),
                resposta -> {
                    aguardando.setText(resposta.texto());
                    botaoEnviar.setDisable(false);
                    campoMensagem.requestFocus();
                },
                erro -> {
                    aguardando.setText(Tarefas.mensagem(erro));
                    aguardando.getStyleClass().add("balao-erro");
                    botaoEnviar.setDisable(false);
                    campoMensagem.requestFocus();
                });
    }

    // balão do paciente à direita, do chatbot à esquerda; devolve o Label para poder trocar o texto depois
    private Label adicionarBalao(String texto, boolean doPaciente) {
        Label balao = new Label(texto);
        balao.setWrapText(true);
        balao.setMaxWidth(LARGURA_MAXIMA_BALAO);
        balao.getStyleClass().add(doPaciente ? "balao-paciente" : "balao-chatbot");

        HBox linha = new HBox(balao);
        linha.setAlignment(doPaciente ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        mensagens.getChildren().add(linha);
        return balao;
    }
}
