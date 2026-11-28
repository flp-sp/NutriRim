package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.exception.ChatbotException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.service.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    // estratégia simples, só para ver se o service repassa tudo certo
    private static class ModoEco implements ModoChatbot {
        @Override
        public String montarInstrucao(ContextoConversa contexto) {
            return "instrução para " + contexto.paciente().getNome();
        }

        @Override
        public boolean respostaEmJson() {
            return true;
        }

        @Override
        public RespostaChatbot tratarResposta(ContextoConversa contexto, String mensagemPaciente, String textoModelo) {
            return new RespostaChatbot("eco: " + textoModelo, null);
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
    private final ChatbotService servico = new ChatbotService(cliente);

    @BeforeEach
    void entrarComoPaciente() {
        Sessao.getInstancia().iniciar(paciente(1, "Alberto Silva Santos"));
    }

    @Test
    void outroPacienteEntrouDuranteARespostaNaoHerdaAConversa() {
        Paciente outro = paciente(2, "Maria Souza");
        ChatbotService servicoComTroca = new ChatbotService(
                new ClienteQueTrocaASessao(() -> Sessao.getInstancia().iniciar(outro)));

        ChatbotException erro = assertThrows(ChatbotException.class,
                () -> servicoComTroca.enviar("posso comer banana?", modoDuvidaSemBanco()));

        assertTrue(erro.getMessage().contains("Nada foi registrado"));
        assertTrue(Sessao.getInstancia().getHistoricoConversa().listar().isEmpty());
    }

    @Test
    void pacienteSaiuDuranteARespostaNadaEhRegistrado() {
        ChatbotService servicoComSaida = new ChatbotService(
                new ClienteQueTrocaASessao(() -> Sessao.getInstancia().encerrar()));

        assertThrows(ChatbotException.class, () -> servicoComSaida.enviar("comi arroz", new ModoEco()));
    }

    @Test
    void mesmoPacienteEntrouDeNovoContinuaValendo() throws Exception {
        ChatbotService servicoMesmoPaciente = new ChatbotService(new ClienteQueTrocaASessao(
                () -> Sessao.getInstancia().iniciar(paciente(1, "Alberto Silva Santos"))));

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
    void recusaMensagemVazia() {
        assertThrows(ValidacaoException.class, () -> servico.enviar("   ", new ModoEco()));
        assertNull(cliente.mensagemRecebida);
    }

    @Test
    void recusaMensagemMuitoLonga() {
        assertThrows(ValidacaoException.class, () -> servico.enviar("a".repeat(2001), new ModoEco()));
    }

    @Test
    void soPacienteLogadoUsaOChatbot() {
        Sessao.getInstancia().encerrar();
        assertThrows(IllegalStateException.class, () -> servico.enviar("comi arroz", new ModoEco()));
    }
}
