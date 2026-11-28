package br.com.nutririm.controller;

import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.service.CredenciaisPaciente;
import br.com.nutririm.service.PacienteService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Controller da tela cadastro-paciente.fxml.
 */
public class CadastroPacienteController {

    // identificação
    @FXML private TextField campoNome;
    @FXML private DatePicker campoNascimento;
    @FXML private ComboBox<Sexo> campoSexo;

    // clínico e tratamento
    @FXML private ComboBox<EstagioDoenca> campoEstagio;
    @FXML private ComboBox<ModalidadeTratamento> campoModalidade;
    @FXML private TextField campoOutrasDoencas;
    @FXML private TextField campoAlergias;

    // antropometria
    @FXML private TextField campoPeso;
    @FXML private TextField campoAltura;
    @FXML private DatePicker campoDataMedicao;
    @FXML private Label rotuloImc;

    // exame
    @FXML private TextField campoPotassio;
    @FXML private TextField campoFosforo;
    @FXML private TextField campoTfge;
    @FXML private DatePicker campoDataExame;

    // prescrição
    @FXML private TextField campoLimiteProteina;
    @FXML private TextField campoLimiteSodio;
    @FXML private TextField campoLimitePotassio;
    @FXML private TextField campoLimiteFosforo;
    @FXML private TextField campoLimiteLiquidos;
    @FXML private DatePicker campoInicioPrescricao;

    // preferências
    @FXML private TextArea campoPreferencias;
    @FXML private TextArea campoMedicamentos;

    @FXML private ScrollPane rolagem;
    @FXML private VBox formulario;
    @FXML private Label mensagemErro;
    @FXML private Button botaoSalvar;

    // resultado
    @FXML private VBox painelCredenciais;
    @FXML private Label rotuloPacienteCadastrado;
    @FXML private TextField campoLoginGerado;
    @FXML private TextField campoSenhaGerada;

    private final PacienteService pacienteService = new PacienteService();

    @FXML
    private void initialize() {
        campoSexo.getItems().setAll(Sexo.values());
        campoEstagio.getItems().setAll(EstagioDoenca.values());
        campoModalidade.getItems().setAll(ModalidadeTratamento.values());

        LocalDate hoje = LocalDate.now();
        for (DatePicker data : List.of(campoNascimento, campoDataMedicao, campoDataExame, campoInicioPrescricao)) {
            Campos.configurarData(data);
        }
        campoDataMedicao.setValue(hoje);
        campoDataExame.setValue(hoje);
        campoInicioPrescricao.setValue(hoje);

        // IMC aparece assim que peso e altura forem preenchidos
        campoPeso.textProperty().addListener((obs, antes, depois) -> atualizarImc());
        campoAltura.textProperty().addListener((obs, antes, depois) -> atualizarImc());
    }

    private void atualizarImc() {
        try {
            Paciente temporario = new Paciente();
            temporario.setPesoKg(Campos.numeroOuZero(campoPeso, "o peso"));
            temporario.setAlturaCm(Campos.numeroOuZero(campoAltura, "a altura"));
            rotuloImc.setText(String.format(Locale.of("pt", "BR"),"IMC: %.1f", temporario.calcularImc()));
        } catch (ValidacaoException | IllegalStateException e) {
            rotuloImc.setText("IMC: —");
        }
    }

    @FXML
    private void salvar() {
        Paciente paciente;
        try {
            paciente = montarPaciente();
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
            return;
        }

        esconderErro();
        botaoSalvar.setDisable(true);
        Tarefas.executar(
                () -> pacienteService.cadastrar(paciente),
                credenciais -> mostrarCredenciais(paciente, credenciais),
                erro -> {
                    mostrarErro(Tarefas.mensagem(erro));
                    botaoSalvar.setDisable(false);
                });
    }

    // lê os campos da tela; as regras (obrigatórios, valores positivos) ficam no PacienteService
    private Paciente montarPaciente() throws ValidacaoException {
        Paciente p = new Paciente();
        p.setNome(campoNome.getText());
        p.setDataNascimento(Campos.data(campoNascimento, "a data de nascimento"));
        p.setSexo(campoSexo.getValue());

        p.setEstagioDoenca(campoEstagio.getValue());
        p.setModalidadeTratamento(campoModalidade.getValue());
        p.setOutrasDoencas(campoOutrasDoencas.getText());
        p.setAlergiaIntolerancia(campoAlergias.getText());

        p.setPesoKg(Campos.numeroOuZero(campoPeso, "o peso"));
        p.setAlturaCm(Campos.numeroOuZero(campoAltura, "a altura"));
        p.setDataMedicao(Campos.data(campoDataMedicao, "a data da medição"));

        p.setPotassio(Campos.numeroOuZero(campoPotassio, "o potássio do exame"));
        p.setFosforo(Campos.numeroOuZero(campoFosforo, "o fósforo do exame"));
        p.setTfge(Campos.numeroOuZero(campoTfge, "a TFGe"));
        p.setDataExame(Campos.data(campoDataExame, "a data do exame"));

        p.setLimiteProteina(Campos.numeroOuZero(campoLimiteProteina, "o limite de proteína"));
        p.setLimiteSodio(Campos.numeroOuZero(campoLimiteSodio, "o limite de sódio"));
        p.setLimitePotassio(Campos.numeroOuZero(campoLimitePotassio, "o limite de potássio"));
        p.setLimiteFosforo(Campos.numeroOuZero(campoLimiteFosforo, "o limite de fósforo"));
        p.setLimiteLiquidos(Campos.numeroOpcional(campoLimiteLiquidos, "o limite de líquidos"));
        p.setDataInicioPrescricao(Campos.data(campoInicioPrescricao, "a data de início da prescrição"));

        p.setPreferenciasAlimentares(campoPreferencias.getText());
        p.setMedicamentos(campoMedicamentos.getText());
        return p;
    }

    private void mostrarCredenciais(Paciente paciente, CredenciaisPaciente credenciais) {
        rotuloPacienteCadastrado.setText(paciente.getNome() + " foi cadastrado. Estes são os dados de acesso:");
        campoLoginGerado.setText(credenciais.login());
        campoSenhaGerada.setText(credenciais.senha());

        formulario.setVisible(false);
        formulario.setManaged(false);
        painelCredenciais.setVisible(true);
        painelCredenciais.setManaged(true);
        rolagem.setVvalue(0);
    }

    private void mostrarErro(String texto) {
        mensagemErro.setText(texto);
        mensagemErro.setVisible(true);
        mensagemErro.setManaged(true);
    }

    private void esconderErro() {
        mensagemErro.setVisible(false);
        mensagemErro.setManaged(false);
    }

    @FXML
    private void cancelar() {
        Navegador.irPara(Tela.PAINEL_NUTRICIONISTA);
    }

    @FXML
    private void voltarParaPacientes() {
        Navegador.irPara(Tela.PAINEL_NUTRICIONISTA);
    }

    @FXML
    private void cadastrarOutro() {
        Navegador.irPara(Tela.CADASTRO_PACIENTE);
    }
}
