package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.RefeicaoDAO;
import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.model.TipoPrompt;
import br.com.nutririm.service.RefeicaoService;
import br.com.nutririm.service.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModoRegistroRefeicaoTest {

    // DAO em memória, para não precisar de banco
    private static class RefeicaoDAOMemoria extends RefeicaoDAO {
        private final List<Refeicao> salvas = new ArrayList<>();

        @Override
        public void salvar(Refeicao refeicao) {
            refeicao.setId(salvas.size() + 1);
            salvas.add(refeicao);
        }
    }

    private static final String JSON_DA_SPEC = """
            {
              "descricao": "Arroz branco, frango grelhado e salada de alface",
              "calorias": 520.0,
              "proteina": 32.5,
              "sodio": 480.0,
              "potassio": 610.0,
              "fosforo": 340.0
            }""";

    // não faz nada: a soma da métrica é testada no RefeicaoServiceTest
    private static class MetricaDiariaDAOMemoria extends MetricaDiariaDAO {
        @Override
        public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) {
            return new MetricaDiaria(idPaciente, data);
        }
    }

    private final RefeicaoDAOMemoria dao = new RefeicaoDAOMemoria();
    private final ModoRegistroRefeicao modo =
            new ModoRegistroRefeicao(new RefeicaoService(dao, new MetricaDiariaDAOMemoria()));

    @BeforeEach
    void entrarComoPaciente() {
        Paciente paciente = new Paciente(1, "Alberto Silva Santos", LocalDate.of(1960, 3, 10), Sexo.M);
        paciente.setId(42);
        Sessao.getInstancia().iniciar(paciente);
    }

    private static ContextoConversa contextoAtual() {
        Sessao sessao = Sessao.getInstancia();
        return new ContextoConversa(sessao.getUsuario(Paciente.class), sessao.getHistoricoConversa());
    }

    @AfterEach
    void sair() {
        Sessao.getInstancia().encerrar();
    }

    @Test
    void tipoDoPromptEhRefeicao() {
        assertEquals(TipoPrompt.REFEICAO, modo.tipo());
    }

    @Test
    void interpretaOJsonDoFormatoDaSpec() throws Exception {
        Refeicao r = modo.interpretar(JSON_DA_SPEC);

        assertEquals("Arroz branco, frango grelhado e salada de alface", r.getDescricao());
        assertEquals(520.0, r.getCalorias());
        assertEquals(32.5, r.getProteina());
        assertEquals(480.0, r.getSodio());
        assertEquals(610.0, r.getPotassio());
        assertEquals(340.0, r.getFosforo());
    }

    @Test
    void aceitaJsonDentroDeBlocoDeCodigo() throws Exception {
        Refeicao r = modo.interpretar("```json\n" + JSON_DA_SPEC + "\n```");
        assertEquals(32.5, r.getProteina());
    }

    @Test
    void recusaJsonSemCampo() {
        assertThrows(ChatbotException.class,
                () -> modo.interpretar("{\"descricao\": \"Arroz\", \"calorias\": 100}"));
    }

    @Test
    void recusaNumeroEscritoComoTexto() {
        assertThrows(ChatbotException.class, () -> modo.interpretar(JSON_DA_SPEC.replace("32.5", "\"32,5\"")));
    }

    @Test
    void recusaDescricaoQueNaoEhTexto() {
        String json = JSON_DA_SPEC.replace("\"Arroz branco, frango grelhado e salada de alface\"", "[\"arroz\"]");
        assertThrows(ChatbotException.class, () -> modo.interpretar(json));
    }

    @Test
    void recusaRespostaQueNaoEhJson() {
        assertThrows(ChatbotException.class, () -> modo.interpretar("Claro! Sua refeição tem 520 kcal."));
    }

    @Test
    void mensagemQueNaoEhRefeicao() {
        String vazio = "{\"descricao\": \"\", \"calorias\": 0, \"proteina\": 0, \"sodio\": 0, \"potassio\": 0, \"fosforo\": 0}";
        ChatbotException erro = assertThrows(ChatbotException.class, () -> modo.interpretar(vazio));
        assertTrue(erro.getMessage().contains("Não identifiquei uma refeição"));
    }

    @Test
    void salvaComOPacienteDaSessaoEMostraResumo() throws Exception {
        RespostaChatbot resposta = modo.tratarResposta(contextoAtual(), "almocei arroz e frango", JSON_DA_SPEC);

        Refeicao salva = dao.salvas.get(0);
        assertSame(salva, resposta.refeicao());
        assertEquals(42, salva.getIdPaciente());
        assertNotNull(salva.getDataHora());
        assertTrue(resposta.texto().startsWith("Refeição registrada: Arroz branco"));
        assertTrue(resposta.texto().contains("Proteína: 32,5 g"));
    }

    @Test
    void instrucaoPedeOFormatoJson() {
        assertTrue(modo.respostaEmJson());
        String instrucao = modo.montarInstrucao(null);
        for (String campo : new String[]{"descricao", "calorias", "proteina", "sodio", "potassio", "fosforo"}) {
            assertTrue(instrucao.contains("\"" + campo + "\""), campo);
        }
    }
}
