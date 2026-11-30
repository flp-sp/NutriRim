package br.com.nutririm.service.chatbot;

import br.com.nutririm.dao.MetricaDiariaDAO;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.MetricaDiaria;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import br.com.nutririm.model.TipoPrompt;
import br.com.nutririm.service.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModoDuvidaTest {

    private final MetricaDiariaDAO metricaDAO = new MetricaDiariaDAO() {
        @Override
        public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) {
            return new MetricaDiaria(idPaciente, data);
        }

        @Override
        public List<ConsumoNutriente> compararComPrescricao(int idPaciente, LocalDate data) {
            return List.of(new ConsumoNutriente("Potássio", "mg", 2250, 2500));
        }
    };

    private final ModoDuvida modo = new ModoDuvida(metricaDAO);
    private Paciente paciente;

    @BeforeEach
    void entrarComoPaciente() {
        paciente = new Paciente(1, "Alberto Silva Santos", LocalDate.of(1960, 3, 10), Sexo.M);
        paciente.setId(42);
        paciente.setEstagioDoenca(EstagioDoenca.G4);
        paciente.setModalidadeTratamento(ModalidadeTratamento.HEMODIALISE);
        paciente.setAlergiaIntolerancia("Lactose");
        paciente.setPesoKg(70);
        paciente.setAlturaCm(175);
        paciente.setLimiteProteina(60);
        paciente.setLimiteSodio(2000);
        paciente.setLimitePotassio(2500);
        paciente.setLimiteFosforo(800);
        paciente.setLimiteLiquidos(1000.0);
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
    void tipoDoPromptEhDuvida() {
        assertEquals(TipoPrompt.DUVIDA, modo.tipo());
    }

    @Test
    void instrucaoLevaDadosDoPacienteEConsumoDeHoje() throws Exception {
        String instrucao = modo.montarInstrucao(contextoAtual());

        assertTrue(instrucao.contains("Estágio da doença renal: G4"));
        assertTrue(instrucao.contains("tratamento: Hemodiálise"));
        assertTrue(instrucao.contains("Alergias e intolerâncias: Lactose"));
        assertTrue(instrucao.contains("potássio 2.500 mg"));
        assertTrue(instrucao.contains("líquidos 1.000 mL"));
        assertTrue(instrucao.contains("Potássio: 2.250 mg de 2.500 mg (90% do limite)"));
        assertTrue(instrucao.contains("Conversa anterior: nenhuma."));
    }

    @Test
    void respostaEmTextoEntraNaMemoriaJuntoComAPergunta() {
        RespostaChatbot resposta = modo.tratarResposta(contextoAtual(), "posso comer banana?", "  Hoje é melhor evitar.  ");

        assertEquals("Hoje é melhor evitar.", resposta.texto());
        assertNull(resposta.refeicao());
        assertFalse(modo.respostaEmJson());

        List<HistoricoConversa.Mensagem> historico = Sessao.getInstancia().getHistoricoConversa().listar();
        assertEquals(List.of(
                new HistoricoConversa.Mensagem(true, "posso comer banana?"),
                new HistoricoConversa.Mensagem(false, "Hoje é melhor evitar.")), historico);
    }

    @Test
    void conversaAnteriorVaiNaInstrucao() throws Exception {
        modo.tratarResposta(contextoAtual(), "posso comer banana?", "Hoje é melhor evitar.");

        String instrucao = modo.montarInstrucao(contextoAtual());

        assertTrue(instrucao.contains("Paciente: posso comer banana?\nAssistente: Hoje é melhor evitar."));
    }

    @Test
    void memoriaGuardaSoAsCincoUltimasMensagens() {
        for (int i = 1; i <= 4; i++) {
            modo.tratarResposta(contextoAtual(), "pergunta " + i, "resposta " + i);
        }

        List<HistoricoConversa.Mensagem> historico = Sessao.getInstancia().getHistoricoConversa().listar();
        assertEquals(5, historico.size());
        assertEquals("resposta 2", historico.get(0).texto());
        assertEquals("resposta 4", historico.get(4).texto());
    }

    @Test
    void sairApagaAMemoria() {
        modo.tratarResposta(contextoAtual(), "pergunta", "resposta");
        Sessao.getInstancia().encerrar();
        assertTrue(Sessao.getInstancia().getHistoricoConversa().listar().isEmpty());
    }

    @Test
    void respostaAtrasadaFicaNaMemoriaDeQuemPerguntou() {
        ContextoConversa doAlberto = contextoAtual();
        Paciente maria = new Paciente(1, "Maria Souza", LocalDate.of(1970, 2, 1), Sexo.F);
        maria.setId(43);
        Sessao.getInstancia().iniciar(maria);   // a Maria entrou antes da resposta do Alberto chegar

        modo.tratarResposta(doAlberto, "posso comer banana?", "Hoje é melhor evitar.");

        assertTrue(Sessao.getInstancia().getHistoricoConversa().listar().isEmpty());
        assertEquals(2, doAlberto.historico().listar().size());
    }

    @Test
    void instrucaoUsaAMemoriaCapturadaENaoADoNovoUsuario() throws Exception {
        ContextoConversa doAlberto = contextoAtual();
        Paciente maria = new Paciente(1, "Maria Souza", LocalDate.of(1970, 2, 1), Sexo.F);
        maria.setId(43);
        Sessao.getInstancia().iniciar(maria);
        Sessao.getInstancia().getHistoricoConversa().adicionar(true, "pergunta da Maria");

        String instrucao = modo.montarInstrucao(doAlberto);

        assertTrue(instrucao.contains("Nome: Alberto Silva Santos"));
        assertFalse(instrucao.contains("pergunta da Maria"));
    }
}
