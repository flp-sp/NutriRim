package br.com.nutririm.service;

import br.com.nutririm.dao.NutricionistaDAO;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Nutricionista;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutenticacaoServiceTest {

    // DAO em memória, para testar as regras sem banco
    private static class NutricionistaDAOMemoria extends NutricionistaDAO {
        private final Map<String, Nutricionista> porEmail = new HashMap<>();

        @Override
        public void salvar(Nutricionista nutricionista) {
            nutricionista.setId(porEmail.size() + 1);
            porEmail.put(nutricionista.getEmail(), nutricionista);
        }

        @Override
        public Nutricionista buscarPorEmail(String email) {
            return porEmail.get(email);
        }

        @Override
        public List<Nutricionista> listar() {
            return new ArrayList<>(porEmail.values());
        }
    }

    private final NutricionistaDAOMemoria dao = new NutricionistaDAOMemoria();
    private final AutenticacaoService servico = new AutenticacaoService(dao, new SenhaService());

    @AfterEach
    void limparSessao() {
        Sessao.getInstancia().encerrar();
    }

    @Test
    void cadastroValidoSalvaComHashEEmailEmMinusculas() throws Exception {
        Nutricionista n = servico.cadastrarNutricionista("  Helena Castro ", " Helena@Clinica.com ", "senha123");

        assertEquals(1, n.getId());
        assertEquals("Helena Castro", n.getNome());
        assertEquals("helena@clinica.com", n.getEmail());
        assertNotEquals("senha123", n.getSenhaHash());
    }

    @Test
    void cadastroRecusaSenhaCurta() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("Helena", "helena@clinica.com", "abc1234"));
        assertTrue(erro.getMessage().contains("8 caracteres"));
    }

    @Test
    void cadastroRecusaSenhaSemNumero() {
        assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("Helena", "helena@clinica.com", "somenteletras"));
    }

    @Test
    void cadastroRecusaSenhaSemLetra() {
        assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("Helena", "helena@clinica.com", "12345678"));
    }

    @Test
    void cadastroRecusaEmailInvalido() {
        assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("Helena", "helena.clinica.com", "senha123"));
    }

    @Test
    void cadastroRecusaNomeVazio() {
        assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("   ", "helena@clinica.com", "senha123"));
    }

    @Test
    void cadastroRecusaEmailRepetidoMesmoComMaiusculas() throws Exception {
        servico.cadastrarNutricionista("Helena", "helena@clinica.com", "senha123");
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.cadastrarNutricionista("Outra", "HELENA@clinica.com", "outra123"));
        assertTrue(erro.getMessage().contains("Já existe"));
        assertEquals(1, dao.listar().size());
    }

    @Test
    void loginCertoAbreASessao() throws Exception {
        Nutricionista cadastrada = servico.cadastrarNutricionista("Helena", "helena@clinica.com", "senha123");

        Nutricionista logada = servico.entrarNutricionista("Helena@Clinica.com", "senha123");

        assertSame(cadastrada, logada);
        assertSame(logada, Sessao.getInstancia().getUsuario(Nutricionista.class));
    }

    @Test
    void loginComSenhaErradaNaoAbreSessao() throws Exception {
        servico.cadastrarNutricionista("Helena", "helena@clinica.com", "senha123");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.entrarNutricionista("helena@clinica.com", "senha999"));
        assertEquals("E-mail ou senha incorretos.", erro.getMessage());
        assertFalse(Sessao.getInstancia().isLogado());
    }

    @Test
    void loginComEmailInexistenteDaAMesmaMensagem() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.entrarNutricionista("ninguem@clinica.com", "senha123"));
        assertEquals("E-mail ou senha incorretos.", erro.getMessage());
    }

    @Test
    void loginComCamposVazios() {
        assertThrows(ValidacaoException.class, () -> servico.entrarNutricionista("", ""));
    }

    @Test
    void sairEncerraASessao() throws Exception {
        servico.cadastrarNutricionista("Helena", "helena@clinica.com", "senha123");
        servico.entrarNutricionista("helena@clinica.com", "senha123");

        servico.sair();

        assertFalse(Sessao.getInstancia().isLogado());
    }
}
