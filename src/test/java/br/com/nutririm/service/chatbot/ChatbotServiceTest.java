package br.com.nutririm.service.chatbot;

import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.service.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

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
        public String montarInstrucao(Paciente paciente) {
            return "instrução para " + paciente.getNome();
        }

        @Override
        public boolean respostaEmJson() {
            return true;
        }

        @Override
        public RespostaChatbot tratarResposta(String mensagemPaciente, String textoModelo) {
            return new RespostaChatbot("eco: " + textoModelo, null);
        }
    }

    private final ClienteFalso cliente = new ClienteFalso();
    private final ChatbotService servico = new ChatbotService(cliente);

    @BeforeEach
    void entrarComoPaciente() {
        Sessao.getInstancia().iniciar(new Paciente(1, "Alberto Silva Santos", LocalDate.of(1960, 3, 10), Sexo.M));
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
