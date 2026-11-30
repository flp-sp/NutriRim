package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.dao.PromptDAO;
import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Prompt;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.model.TipoPrompt;
import br.com.nutririm.service.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatbotServiceTest {

    // guarda o que foi enviado e devolve um texto fixo
    private static class ClienteFalso extends GeminiClient {
        String instrucaoRecebida;
        String mensagemRecebida;
        boolean jsonPedido;

        @Override
        public String gerar(String instrucao, String mensagem, boolean respostaEmJson) {
            instrucaoRecebida = instrucao;
            mensagemRecebida = mensagem;
            jsonPedido = respostaEmJson;
            return "resposta do modelo";
        }
    }

    // cliente que sempre falha, como quando a API está fora do ar
    private static class ClienteComFalha extends GeminiClient {
        @Override
        public String gerar(String instrucao, String mensagem, boolean respostaEmJson) throws ChatbotException {
            throw new ChatbotException("O Gemini está indisponível no momento.");
        }
    }

    // DAO em memória, para não precisar de banco
    private static class PromptDAOMemoria extends PromptDAO {
        private final List<Prompt> salvos = new ArrayList<>();

        @Override
        public void salvar(Prompt prompt) {
            prompt.setId(salvos.size() + 1);
            salvos.add(prompt);
        }
    }

    private static class PromptDAOComFalha extends PromptDAO {
        @Override
        public void salvar(Prompt prompt) throws DAOException {
            throw new DAOException("falha ao salvar");
        }
    }

    // estratégia simples, só para ver se o service repassa tudo certo
    private static class ModoEco implements ModoChatbot {
        @Override
        public TipoPrompt tipo() {
            return TipoPrompt.DUVIDA;
        }

        @Override
        public String montarInstrucao(ContextoConversa contexto) {
            return "instrução para " + contexto.paciente().getNome();
        }

        @Override
        public boolean respostaEmJson() {
            return true;
        }

        @Override
        public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo)
                throws ChatbotException {
            return new RespostaChatbot("eco: " + textoModelo, null);
        }
    }

    // simula o modo de refeição: a resposta exibida é o resumo, não o JSON
    private static class ModoRefeicaoEco extends ModoEco {
        @Override
        public TipoPrompt tipo() {
            return TipoPrompt.REFEICAO;
        }

        @Override
        public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo) {
            return new RespostaChatbot("Refeição registrada: arroz", null);
        }
    }

    private static class ModoComFalhaNoTratamento extends ModoEco {
        @Override
        public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo)
                throws ChatbotException {
            throw new ChatbotException("A resposta do Gemini veio fora do formato esperado.");
        }
    }

    // cliente que troca o usuário logado enquanto "espera" o Gemini
    private static class ClienteQueTrocaASessao extends GeminiClient {
        private final Runnable trocaDeSessao;

        ClienteQueTrocaASessao(Runnable trocaDeSessao) {
            this.trocaDeSessao = trocaDeSessao;
        }

        @Override
        public String gerar(String instrucao, String mensagem, boolean respostaEmJson) {
            trocaDeSessao.run();
            return "Hoje é melhor evitar banana.";
        }
    }

    // modo de dúvida sem banco: a métrica do dia volta vazia
    private static ModoDuvida modoDuvidaSemBanco() {
        return new ModoDuvida(new MetricaDiariaDAO() {
            @Override
            public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) {
                return new MetricaDiaria(idPaciente, data);
            }

            @Override
            public List<ConsumoNutriente> compararComPrescricao(int idPaciente, LocalDate data) {
                return List.of();
            }
        });
    }

    private static Paciente paciente(int id, String nome) {
        Paciente paciente = new Paciente(1, nome, LocalDate.of(1960, 3, 10), Sexo.M);
        paciente.setId(id);
        paciente.setEstagioDoenca(EstagioDoenca.G3A);
        paciente.setModalidadeTratamento(ModalidadeTratamento.CONSERVADOR);
        paciente.setPesoKg(70);
        paciente.setAlturaCm(175);
        return paciente;
    }

    private final ClienteFalso cliente = new ClienteFalso();
    private final PromptDAOMemoria promptDAO = new PromptDAOMemoria();
    private final ChatbotService servico = new ChatbotService(cliente, promptDAO);

    @BeforeEach
    void entrarComoPaciente() {
        Sessao.getInstancia().iniciar(paciente(1, "Alberto Silva Santos"));
    }

    @Test
    void outroPacienteEntrouDuranteARespostaNaoHerdaAConversa() {
        Paciente outro = paciente(2, "Maria Souza");
        ChatbotService servicoComTroca = new ChatbotService(
                new ClienteQueTrocaASessao(() -> Sessao.getInstancia().iniciar(outro)), promptDAO);

        ChatbotException erro = assertThrows(ChatbotException.class,
                () -> servicoComTroca.enviar("posso comer banana?", modoDuvidaSemBanco()));

        assertTrue(erro.getMessage().contains("Nada foi registrado"));
        assertTrue(Sessao.getInstancia().getHistoricoConversa().listar().isEmpty());
        assertTrue(promptDAO.salvos.isEmpty());
    }

    @Test
    void pacienteSaiuDuranteARespostaNadaEhRegistrado() {
        ChatbotService servicoComSaida = new ChatbotService(
                new ClienteQueTrocaASessao(() -> Sessao.getInstancia().encerrar()), promptDAO);

        assertThrows(ChatbotException.class, () -> servicoComSaida.enviar("comi arroz", new ModoEco()));
        assertTrue(promptDAO.salvos.isEmpty());
    }

    @Test
    void mesmoPacienteEntrouDeNovoContinuaValendo() throws Exception {
        ChatbotService servicoMesmoPaciente = new ChatbotService(new ClienteQueTrocaASessao(
                () -> Sessao.getInstancia().iniciar(paciente(1, "Alberto Silva Santos"))), promptDAO);

        RespostaChatbot resposta = servicoMesmoPaciente.enviar("comi arroz", new ModoEco());

        assertEquals("eco: Hoje é melhor evitar banana.", resposta.texto());
    }

    @AfterEach
    void sair() {
        Sessao.getInstancia().encerrar();
    }

    @Test
    void usaAEstrategiaParaMontarOPedidoETratarAResposta() throws Exception {
        RespostaChatbot resposta = servico.enviar("  comi arroz  ", new ModoEco());

        assertEquals("instrução para Alberto Silva Santos", cliente.instrucaoRecebida);
        assertEquals("comi arroz", cliente.mensagemRecebida);
        assertTrue(cliente.jsonPedido);
        assertEquals("eco: resposta do modelo", resposta.texto());
        assertNull(resposta.refeicao());
    }

    @Test
    void registraPromptComARespostaExibida() throws Exception {
        servico.enviar("comi arroz", new ModoEco());

        assertEquals(1, promptDAO.salvos.size());
        Prompt salvo = promptDAO.salvos.get(0);
        assertEquals(1, salvo.getIdPaciente());
        assertEquals(TipoPrompt.DUVIDA, salvo.getTipo());
        assertEquals("comi arroz", salvo.getPromptUsuario());
        assertEquals("eco: resposta do modelo", salvo.getRespostaModelo());
        assertNotNull(salvo.getDataHorario());
    }

    @Test
    void registraResumoExibidoNoModoRefeicao() throws Exception {
        servico.enviar("comi arroz", new ModoRefeicaoEco());

        assertEquals(1, promptDAO.salvos.size());
        Prompt salvo = promptDAO.salvos.get(0);
        assertEquals(TipoPrompt.REFEICAO, salvo.getTipo());
        assertEquals("Refeição registrada: arroz", salvo.getRespostaModelo());
    }

    @Test
    void registraPromptComRespostaNulaQuandoOGeminiFalha() {
        ChatbotService servicoComFalha = new ChatbotService(new ClienteComFalha(), promptDAO);

        assertThrows(ChatbotException.class, () -> servicoComFalha.enviar("comi arroz", new ModoEco()));

        assertEquals(1, promptDAO.salvos.size());
        Prompt salvo = promptDAO.salvos.get(0);
        assertEquals("comi arroz", salvo.getPromptUsuario());
        assertNull(salvo.getRespostaModelo());
    }

    @Test
    void registraPromptComRespostaNulaQuandoARespostaNaoPodeSerTratada() {
        assertThrows(ChatbotException.class,
                () -> servico.enviar("comi arroz", new ModoComFalhaNoTratamento()));

        assertEquals(1, promptDAO.salvos.size());
        assertNull(promptDAO.salvos.get(0).getRespostaModelo());
    }

    @Test
    void falhaAoSalvarPromptNaoInterrompeOChat() throws Exception {
        ChatbotService servicoComFalhaNoBanco = new ChatbotService(cliente, new PromptDAOComFalha());

        RespostaChatbot resposta = servicoComFalhaNoBanco.enviar("comi arroz", new ModoEco());

        assertEquals("eco: resposta do modelo", resposta.texto());
    }

    @Test
    void recusaMensagemVazia() {
        assertThrows(ValidacaoException.class, () -> servico.enviar("   ", new ModoEco()));
        assertNull(cliente.mensagemRecebida);
        assertTrue(promptDAO.salvos.isEmpty());
    }

    @Test
    void recusaMensagemMuitoLonga() {
        assertThrows(ValidacaoException.class, () -> servico.enviar("a".repeat(2001), new ModoEco()));
        assertTrue(promptDAO.salvos.isEmpty());
    }

    @Test
    void soPacienteLogadoUsaOChatbot() {
        Sessao.getInstancia().encerrar();
        assertThrows(IllegalStateException.class, () -> servico.enviar("comi arroz", new ModoEco()));
        assertTrue(promptDAO.salvos.isEmpty());
    }
}
