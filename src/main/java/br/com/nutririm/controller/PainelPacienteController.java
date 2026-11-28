package br.com.nutririm.controller;

import br.com.nutririm.model.Paciente;
import br.com.nutririm.service.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * Controller da tela painel-paciente.fxml: mostra os dados atuais e a prescrição do paciente logado.
 */
public class PainelPacienteController {

    @FXML
    private Label saudacao;
    @FXML
    private Label resumo;
    @FXML
    private GridPane tabelaDados;
    @FXML
    private GridPane tabelaTratamento;
    @FXML
    private GridPane tabelaPrescricao;
    @FXML
    private GridPane tabelaExame;

    @FXML
    private void initialize() {
        Paciente p = Sessao.getInstancia().getUsuario(Paciente.class);

        saudacao.setText("Olá, " + p.getNome());
        resumo.setText("Login: " + p.getLogin());

        adicionarLinha(tabelaDados, "Idade", p.calcularIdade() + " anos");
        adicionarLinha(tabelaDados, "Sexo", p.getSexo().getDescricao());
        adicionarLinha(tabelaDados, "Peso", Formatos.numero(p.getPesoKg(), 1, "kg"));
        adicionarLinha(tabelaDados, "Altura", Formatos.numero(p.getAlturaCm(), 1, "cm"));
        adicionarLinha(tabelaDados, "IMC", Formatos.numeroFixo(p.calcularImc(), 1));
        adicionarLinha(tabelaDados, "Medido em", Formatos.data(p.getDataMedicao()));

        adicionarLinha(tabelaTratamento, "Estágio da doença", p.getEstagioDoenca().getCodigo());
        adicionarLinha(tabelaTratamento, "Modalidade", p.getModalidadeTratamento().getDescricao());
        adicionarLinha(tabelaTratamento, "Outras doenças", Formatos.texto(p.getOutrasDoencas()));
        adicionarLinha(tabelaTratamento, "Alergias", Formatos.texto(p.getAlergiaIntolerancia()));
        adicionarLinha(tabelaTratamento, "Medicamentos", Formatos.texto(p.getMedicamentos()));

        adicionarLinha(tabelaPrescricao, "Proteína", Formatos.numero(p.getLimiteProteina(), 1, "g"));
        adicionarLinha(tabelaPrescricao, "Sódio", Formatos.numero(p.getLimiteSodio(), 0, "mg"));
        adicionarLinha(tabelaPrescricao, "Potássio", Formatos.numero(p.getLimitePotassio(), 0, "mg"));
        adicionarLinha(tabelaPrescricao, "Fósforo", Formatos.numero(p.getLimiteFosforo(), 0, "mg"));
        adicionarLinha(tabelaPrescricao, "Líquidos", p.temRestricaoHidrica()
                ? Formatos.numero(p.getLimiteLiquidos(), 0, "mL")
                : "Sem restrição");
        adicionarLinha(tabelaPrescricao, "Desde", Formatos.data(p.getDataInicioPrescricao()));

        adicionarLinha(tabelaExame, "Potássio", Formatos.numero(p.getPotassio(), 2, "mEq/L"));
        adicionarLinha(tabelaExame, "Fósforo", Formatos.numero(p.getFosforo(), 2, "mg/dL"));
        adicionarLinha(tabelaExame, "TFGe", Formatos.numero(p.getTfge(), 1, "mL/min/1,73 m²"));
        adicionarLinha(tabelaExame, "Data do exame", Formatos.data(p.getDataExame()));
    }

    // cada linha é "rótulo   valor"
    private void adicionarLinha(GridPane tabela, String rotulo, String valor) {
        int linha = tabela.getRowCount();
        Label nome = new Label(rotulo);
        nome.getStyleClass().add("dado-rotulo");
        Label conteudo = new Label(valor);
        conteudo.getStyleClass().add("dado-valor");
        conteudo.setWrapText(true);
        tabela.addRow(linha, nome, conteudo);
    }
}
