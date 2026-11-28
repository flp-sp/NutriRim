package br.com.nutririm.controller;

import br.com.nutririm.model.Paciente;
import br.com.nutririm.service.Sessao;
import br.com.nutririm.service.chatbot.ChatbotService;
import br.com.nutririm.service.chatbot.ModoChatbot;
import br.com.nutririm.service.chatbot.ModoDuvida;
import br.com.nutririm.service.chatbot.ModoRegistroRefeicao;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller da tela chatbot.fxml. O paciente escolhe o modo (registrar refeição ou tirar dúvida)
 * e o controller passa a estratégia correspondente para o ChatbotService.
 */
public class ChatbotController {

    private static final double LARGURA_MAXIMA_BALAO = 560;

    @FXML
    private Label subtitulo;
    @FXML
    private ToggleGroup grupoModo;
    @FXML
    private ToggleButton opcaoRegistro;
    @FXML
    private ScrollPane rolagemMensagens;
    @FXML
    private VBox mensagens;
    @FXML
    private TextArea campoMensagem;
    @FXML
    private Button botaoEnviar;

    private final ChatbotService chatbot = new ChatbotService();
    private final ModoChatbot modoRegistro = new ModoRegistroRefeicao();
    private final ModoChatbot modoDuvida = new ModoDuvida();

    @FXML
    private void initialize() {
        String primeiroNome = Sessao.getInstancia().getUsuario(Paciente.class).getNome().split(" ")[0];
        adicionarBalao("Olá, " + primeiroNome + "! Em \"Registrar refeição\", me conte o que você comeu e eu "
                + "registro os nutrientes. Em \"Tirar dúvida\", pergunte sobre a sua alimentação.", false);

        // não deixa o grupo ficar sem modo marcado
        grupoModo.selectedToggleProperty().addListener((obs, antes, depois) -> {
            if (depois == null) {
                grupoModo.selectToggle(antes);
            } else {
                atualizarModo();
            }
        });
        atualizarModo();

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

    private boolean isRegistro() {
        return opcaoRegistro.isSelected();
    }

    private void atualizarModo() {
        if (isRegistro()) {
            subtitulo.setText("Descreva o que você comeu. Os nutrientes são estimados e a refeição é registrada.");
            campoMensagem.setPromptText("Ex.: almocei arroz, feijão, um filé de frango grelhado e salada de alface");
        } else {
            subtitulo.setText("Pergunte sobre a sua alimentação. A resposta considera seus limites e o consumo de hoje.");
            campoMensagem.setPromptText("Ex.: ainda posso comer uma banana hoje?");
        }
    }

    @FXML
    private void enviar() {
        String texto = campoMensagem.getText();
        if (texto == null || texto.isBlank() || botaoEnviar.isDisabled()) {
            return;
        }

        ModoChatbot modo = isRegistro() ? modoRegistro : modoDuvida;
        adicionarBalao(texto.strip(), true);
        campoMensagem.clear();
        Label aguardando = adicionarBalao(isRegistro() ? "Analisando a refeição..." : "Pensando na resposta...", false);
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
