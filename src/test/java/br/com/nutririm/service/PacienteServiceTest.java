package br.com.nutririm.service;

import br.com.nutririm.dao.PacienteDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacienteServiceTest {

    // DAO em memória, para testar as regras sem banco
    private static class PacienteDAOMemoria extends PacienteDAO {
        private final List<Paciente> pacientes = new ArrayList<>();

        @Override
        public void salvar(Paciente paciente) throws DAOException {
            paciente.setId(pacientes.size() + 1);
            pacientes.add(paciente);
        }

        @Override
        public List<Paciente> listarPorNutricionista(int idNutricionista) {
            return pacientes.stream().filter(p -> p.getIdNutricionista() == idNutricionista).toList();
        }

        @Override
        public Set<String> buscarLoginsComBase(String base) {
            return pacientes.stream()
                    .map(Paciente::getLogin)
                    .filter(l -> l.toLowerCase(Locale.ROOT).startsWith(base.toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toSet());
        }
    }

    private final PacienteDAOMemoria dao = new PacienteDAOMemoria();
    private final SenhaService senhaService = new SenhaService();
    private final PacienteService servico = new PacienteService(dao, new GeradorCredenciais(), senhaService);

    @BeforeEach
    void entrarComoNutricionista() {
        Sessao.getInstancia().iniciar(new Nutricionista(7, "Helena Castro", "helena@clinica.com", "hash"));
    }

    @AfterEach
    void sair() {
        Sessao.getInstancia().encerrar();
    }

    private Paciente pacienteValido(String nome) {
        Paciente p = new Paciente(0, nome, LocalDate.of(1960, 3, 10), Sexo.M);
        p.setEstagioDoenca(EstagioDoenca.G3A);
        p.setModalidadeTratamento(ModalidadeTratamento.CONSERVADOR);
        p.setPesoKg(70);
        p.setAlturaCm(175);
        p.setDataMedicao(LocalDate.of(2026, 11, 1));
        p.setPotassio(5.2);
        p.setFosforo(4.8);
        p.setTfge(42.5);
        p.setDataExame(LocalDate.of(2026, 11, 1));
        p.setLimiteProteina(60);
        p.setLimiteSodio(2000);
        p.setLimitePotassio(2500);
        p.setLimiteFosforo(800);
        p.setDataInicioPrescricao(LocalDate.of(2026, 11, 1));
        return p;
    }

    @Test
    void cadastroGeraLoginSenhaEVinculaAoNutricionistaLogado() throws Exception {
        Paciente paciente = pacienteValido("Alberto Silva Santos");

        CredenciaisPaciente credenciais = servico.cadastrar(paciente);

        assertEquals("AlbertoSantos", credenciais.login());
        assertEquals(8, credenciais.senha().length());
        assertEquals(7, paciente.getIdNutricionista());
        assertTrue(senhaService.verificar(credenciais.senha(), paciente.getSenhaHash()));
    }

    @Test
    void nomesRepetidosGanhamSufixo() throws Exception {
        servico.cadastrar(pacienteValido("Alberto Silva Santos"));
        CredenciaisPaciente segundo = servico.cadastrar(pacienteValido("Alberto Costa Santos"));
        CredenciaisPaciente terceiro = servico.cadastrar(pacienteValido("alberto santos"));

        assertEquals("AlbertoSantos001", segundo.login());
        assertEquals("AlbertoSantos002", terceiro.login());
    }

    @Test
    void listaSoOsPacientesDoNutricionistaLogado() throws Exception {
        servico.cadastrar(pacienteValido("Alberto Silva Santos"));
        Sessao.getInstancia().iniciar(new Nutricionista(8, "Outra", "outra@clinica.com", "hash"));
        servico.cadastrar(pacienteValido("Maria Souza"));

        List<Paciente> lista = servico.listarDoNutricionistaLogado();

        assertEquals(1, lista.size());
        assertEquals("Maria Souza", lista.get(0).getNome());
    }

    @Test
    void textosOpcionaisVaziosViramNull() throws Exception {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setOutrasDoencas("   ");
        paciente.setMedicamentos(" Losartana ");

        servico.cadastrar(paciente);

        assertNull(paciente.getOutrasDoencas());
        assertEquals("Losartana", paciente.getMedicamentos());
    }

    @Test
    void restricaoHidricaEhOpcional() throws Exception {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setLimiteLiquidos(null);
        servico.cadastrar(paciente);
        assertNull(paciente.getLimiteLiquidos());
    }

    @Test
    void recusaNomeVazio() {
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(pacienteValido("  ")));
    }

    @Test
    void recusaNascimentoNoFuturo() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setDataNascimento(LocalDate.now().plusDays(1));
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
    }

    @Test
    void recusaSemEstagio() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setEstagioDoenca(null);
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
        assertEquals("Informe o estágio da doença.", erro.getMessage());
    }

    @Test
    void recusaPesoZerado() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setPesoKg(0);
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
    }

    @Test
    void recusaLimiteDeLiquidosNegativo() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setLimiteLiquidos(-100.0);
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
    }

    @Test
    void recusaValorMaiorQueOBancoSuporta() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setPesoKg(1000);
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
    }

    @Test
    void recusaSemNutricionistaLogado() {
        Sessao.getInstancia().encerrar();
        assertThrows(IllegalStateException.class, () -> servico.cadastrar(pacienteValido("Alberto Santos")));
    }

    @Test
    void recusaValorQueNaoEhNumero() {
        Paciente paciente = pacienteValido("Alberto Santos");
        paciente.setLimiteProteina(Double.NaN);
        assertThrows(ValidacaoException.class, () -> servico.cadastrar(paciente));
    }

    @Test
    void nomeSemLetrasLatinasDaMensagemClara() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.cadastrar(pacienteValido("李 王")));
        assertTrue(erro.getMessage().contains("alfabeto latino"));
    }

    @Test
    void loginPegoAoMesmoTempoTentaOProximoSufixo() throws Exception {
        // simula outro cadastro gravando "AlbertoSantos" logo antes do nosso INSERT
        PacienteDAOMemoria daoComCorrida = new PacienteDAOMemoria() {
            private boolean primeiraVez = true;

            @Override
            public void salvar(Paciente paciente) throws DAOException {
                if (primeiraVez) {
                    primeiraVez = false;
                    Paciente outro = pacienteValido("Alberto Outro Santos");
                    outro.setLogin(paciente.getLogin());
                    super.salvar(outro);
                    throw new DAOException("Erro ao salvar o paciente", new SQLException("valor duplicado", "23505"));
                }
                super.salvar(paciente);
            }
        };
        PacienteService servicoComCorrida = new PacienteService(daoComCorrida, new GeradorCredenciais(), senhaService);

        CredenciaisPaciente credenciais = servicoComCorrida.cadastrar(pacienteValido("Alberto Santos"));

        assertEquals("AlbertoSantos001", credenciais.login());
    }

    @Test
    void outroErroDeBancoNaoTentaDeNovo() {
        PacienteDAOMemoria daoComErro = new PacienteDAOMemoria() {
            @Override
            public void salvar(Paciente paciente) throws DAOException {
                throw new DAOException("Erro ao salvar o paciente", new SQLException("sem conexão", "08006"));
            }
        };
        PacienteService servicoComErro = new PacienteService(daoComErro, new GeradorCredenciais(), senhaService);

        DAOException erro = assertThrows(DAOException.class,
                () -> servicoComErro.cadastrar(pacienteValido("Alberto Santos")));
        assertFalse(erro.violouUnicidade());
    }
}
