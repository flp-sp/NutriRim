package br.com.nutririm.controller;

import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.ResumoDia;
import br.com.nutririm.service.DashboardService;
import br.com.nutririm.service.DashboardService.ConsumoDoDia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Controller da tela dashboard.fxml: consumo do dia comparado com a prescrição.
 * Regras e aparência de alertas de limite ainda estão a definir (docs/SPECS/dashboard.md).
 */
public class DashboardController {

    private static final DateTimeFormatter DATA_POR_EXTENSO =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.of("pt", "BR"));
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Label rotuloData;
    @FXML
    private Label mensagem;
    @FXML
    private GridPane gradeNutrientes;
    @FXML
    private VBox listaRefeicoes;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        LocalDate hoje = LocalDate.now();
        rotuloData.setText(DATA_POR_EXTENSO.format(hoje));
        Tarefas.executar(
                () -> dashboardService.carregar(hoje),
                this::mostrar,
                erro -> mensagem.setText(Tarefas.mensagem(erro)));
    }

    private void mostrar(ConsumoDoDia consumo) {
        ResumoDia resumo = consumo.resumo();
        int quantidade = resumo.quantidadeRefeicoes();
        mensagem.setText((quantidade == 1 ? "1 refeição registrada" : quantidade + " refeições registradas")
                + " · " + Formatos.numero(resumo.totalCalorias(), 0) + " kcal");

        List<ConsumoNutriente> nutrientes = consumo.nutrientes();
        for (int i = 0; i < nutrientes.size(); i++) {
            gradeNutrientes.add(criarCartao(nutrientes.get(i)), i % 2, i / 2);
        }

        if (consumo.refeicoes().isEmpty()) {
            Label vazio = new Label("Nenhuma refeição registrada hoje. Use o Chatbot para registrar o que você comeu.");
            vazio.getStyleClass().add("texto-secundario");
            vazio.setWrapText(true);
            listaRefeicoes.getChildren().add(vazio);
        }
        consumo.refeicoes().forEach(refeicao -> listaRefeicoes.getChildren().add(criarLinha(refeicao)));
    }

    // cartão com consumido, limite e barra de progresso
    private VBox criarCartao(ConsumoNutriente n) {
        Label nome = new Label(n.nutriente());
        nome.getStyleClass().add("titulo-secao");

        Label valores = new Label(Formatos.numero(n.consumido(), 1) + " " + n.unidade()
                + " de " + Formatos.numero(n.limite(), 1) + " " + n.unidade());
        valores.getStyleClass().add("dado-valor");

        ProgressBar barra = new ProgressBar(Math.min(1.0, n.percentual() / 100));
        barra.setMaxWidth(Double.MAX_VALUE);
        barra.getStyleClass().add("barra-consumo");

        String detalhe = Formatos.numero(n.percentual(), 0) + "% do limite diário";
        if (n.consumido() < n.limite()) {
            detalhe += " · restam " + Formatos.numero(n.restante(), 1) + " " + n.unidade();
        }
        Label rodape = new Label(detalhe);
        rodape.getStyleClass().add("texto-secundario");

        VBox cartao = new VBox(10, nome, valores, barra, rodape);
        cartao.getStyleClass().add("cartao");
        return cartao;
    }

    // linha da lista: horário, descrição e nutrientes da refeição
    private HBox criarLinha(Refeicao r) {
        Label hora = new Label(HORA.format(r.getDataHora()));
        hora.getStyleClass().add("refeicao-hora");
        hora.setMinWidth(56);

        Label descricao = new Label(r.getDescricao());
        descricao.getStyleClass().add("dado-valor");
        descricao.setWrapText(true);

        Label nutrientes = new Label(Formatos.numero(r.getCalorias(), 0) + " kcal · "
                + "Proteína " + Formatos.numero(r.getProteina(), 1) + " g · "
                + "Sódio " + Formatos.numero(r.getSodio(), 0) + " mg · "
                + "Potássio " + Formatos.numero(r.getPotassio(), 0) + " mg · "
                + "Fósforo " + Formatos.numero(r.getFosforo(), 0) + " mg");
        nutrientes.getStyleClass().add("texto-secundario");
        nutrientes.setWrapText(true);

        VBox textos = new VBox(4, descricao, nutrientes);
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(12, hora, textos);
        linha.getStyleClass().add("refeicao-linha");
        return linha;
    }
}
