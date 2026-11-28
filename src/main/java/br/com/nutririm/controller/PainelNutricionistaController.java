package br.com.nutririm.controller;

import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.service.PacienteService;
import br.com.nutririm.service.Sessao;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.function.Function;

/**
 * Controller da tela painel-nutricionista.fxml: lista os pacientes do nutricionista logado.
 */
public class PainelNutricionistaController {

    @FXML
    private Label saudacao;
    @FXML
    private Label resumo;
    @FXML
    private TableView<Paciente> tabelaPacientes;
    @FXML
    private TableColumn<Paciente, String> colunaNome;
    @FXML
    private TableColumn<Paciente, String> colunaLogin;
    @FXML
    private TableColumn<Paciente, String> colunaIdade;
    @FXML
    private TableColumn<Paciente, String> colunaEstagio;
    @FXML
    private TableColumn<Paciente, String> colunaModalidade;

    private final PacienteService pacienteService = new PacienteService();
    private final Label avisoTabela = new Label();

    @FXML
    private void initialize() {
        Nutricionista nutricionista = Sessao.getInstancia().getUsuario(Nutricionista.class);
        saudacao.setText("Olá, " + nutricionista.getNome());

        configurarColuna(colunaNome, Paciente::getNome);
        configurarColuna(colunaLogin, Paciente::getLogin);
        configurarColuna(colunaIdade, p -> String.valueOf(p.calcularIdade()));
        configurarColuna(colunaEstagio, p -> p.getEstagioDoenca().getCodigo());
        configurarColuna(colunaModalidade, p -> p.getModalidadeTratamento().getDescricao());
        tabelaPacientes.setPlaceholder(avisoTabela);

        carregarPacientes();
    }

    private void configurarColuna(TableColumn<Paciente, String> coluna, Function<Paciente, String> valor) {
        coluna.setCellValueFactory(celula -> new ReadOnlyStringWrapper(valor.apply(celula.getValue())));
    }

    private void carregarPacientes() {
        avisoTabela.setText("Carregando...");
        Tarefas.executar(
                pacienteService::listarDoNutricionistaLogado,
                this::mostrarPacientes,
                erro -> avisoTabela.setText(Tarefas.mensagem(erro)));
    }

    private void mostrarPacientes(List<Paciente> pacientes) {
        tabelaPacientes.setItems(FXCollections.observableList(pacientes));
        avisoTabela.setText("Nenhum paciente cadastrado.");
        int total = pacientes.size();
        resumo.setText(total == 1 ? "1 paciente acompanhado" : total + " pacientes acompanhados");
    }

    @FXML
    private void novoPaciente() {
        Navegador.irPara(Tela.CADASTRO_PACIENTE);
    }
}
