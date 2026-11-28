package br.com.nutririm.controller;

import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Usuario;
import br.com.nutririm.service.AutenticacaoService;
import br.com.nutririm.service.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Set;

/**
 * Controller da barra-lateral.fxml. Mostra quem está logado, o menu de telas e o botão de sair.
 */
public class BarraLateralController {

    /** Item do menu: texto, tela que abre e telas em que ele aparece destacado. */
    private record ItemMenu(String texto, Tela destino, Set<Tela> ativoEm) {
    }

    private static final List<ItemMenu> MENU_NUTRICIONISTA = List.of(
            new ItemMenu("Pacientes", Tela.PAINEL_NUTRICIONISTA,
                    Set.of(Tela.PAINEL_NUTRICIONISTA, Tela.CADASTRO_PACIENTE)));

    private static final List<ItemMenu> MENU_PACIENTE = List.of(
            new ItemMenu("Meus dados", Tela.PAINEL_PACIENTE, Set.of(Tela.PAINEL_PACIENTE)),
            new ItemMenu("Consumo do dia", Tela.DASHBOARD, Set.of(Tela.DASHBOARD)),
            new ItemMenu("Chatbot", Tela.CHATBOT, Set.of(Tela.CHATBOT)));

    @FXML
    private Label etiquetaArea;
    @FXML
    private VBox menu;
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

        montarMenu(usuario instanceof Paciente ? MENU_PACIENTE : MENU_NUTRICIONISTA);
    }

    private void montarMenu(List<ItemMenu> itens) {
        Tela atual = Navegador.getTelaAtual();
        for (ItemMenu item : itens) {
            Button botao = new Button(item.texto());
            botao.getStyleClass().setAll("item-menu");
            if (item.ativoEm().contains(atual)) {
                botao.getStyleClass().add("item-menu-ativo");
            }
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setOnAction(evento -> Navegador.irPara(item.destino()));
            menu.getChildren().add(botao);
        }
    }

    @FXML
    private void sair() {
        new AutenticacaoService().sair();
        Navegador.irPara(Tela.LOGIN);
    }
}
