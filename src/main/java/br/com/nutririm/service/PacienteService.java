package br.com.nutririm.service;

import br.com.nutririm.dao.PacienteDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.model.Paciente;

import java.time.LocalDate;
import java.util.List;

/**
 * Cadastro e consulta de pacientes pelo nutricionista logado.
 */
public class PacienteService {

    private static final int TAMANHO_MAXIMO_NOME = 120;
    private static final int TAMANHO_MAXIMO_TEXTO = 255;
    private static final int MAXIMO_TENTATIVAS_LOGIN = 3;

    private final PacienteDAO pacienteDAO;
    private final GeradorCredenciais gerador;
    private final SenhaService senhaService;

    public PacienteService() {
        this(new PacienteDAO(), new GeradorCredenciais(), new SenhaService());
    }

    public PacienteService(PacienteDAO pacienteDAO, GeradorCredenciais gerador, SenhaService senhaService) {
        this.pacienteDAO = pacienteDAO;
        this.gerador = gerador;
        this.senhaService = senhaService;
    }

    public List<Paciente> listarDoNutricionistaLogado() throws DAOException {
        Nutricionista nutricionista = Sessao.getInstancia().getUsuario(Nutricionista.class);
        return pacienteDAO.listarPorNutricionista(nutricionista.getId());
    }

    // valida, gera login e senha, salva e devolve as credenciais para o nutricionista repassar ao paciente
    public CredenciaisPaciente cadastrar(Paciente paciente) throws ValidacaoException, DAOException {
        Nutricionista nutricionista = Sessao.getInstancia().getUsuario(Nutricionista.class);
        validar(paciente);

        String base;
        try {
            base = gerador.gerarLoginBase(paciente.getNome());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Não foi possível gerar o login com este nome. Use letras do alfabeto latino.");
        }
        String senha = gerador.gerarSenha();
        paciente.setIdNutricionista(nutricionista.getId());
        paciente.setSenhaHash(senhaService.gerarHash(senha));

        // se outro cadastro pegar o mesmo login ao mesmo tempo, o banco recusa (UNIQUE) e tentamos o próximo sufixo
        for (int tentativa = 1; ; tentativa++) {
            paciente.setLogin(gerador.escolherLogin(base, pacienteDAO.buscarLoginsComBase(base)));
            try {
                pacienteDAO.salvar(paciente);
                return new CredenciaisPaciente(paciente.getLogin(), senha);
            } catch (DAOException e) {
                if (!e.violouUnicidade() || tentativa == MAXIMO_TENTATIVAS_LOGIN) {
                    throw e;
                }
            }
        }
    }

    void validar(Paciente p) throws ValidacaoException {
        // identificação
        String nome = p.getNome() == null ? "" : p.getNome().strip().replaceAll("\\s+", " ");
        if (nome.isEmpty()) {
            throw new ValidacaoException("Informe o nome completo.");
        }
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw new ValidacaoException("O nome pode ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        if (!nome.matches(".*\\p{L}.*")) {
            throw new ValidacaoException("O nome precisa ter letras.");
        }
        p.setNome(nome);
        exigirData(p.getDataNascimento(), "a data de nascimento");
        if (p.getDataNascimento().isAfter(LocalDate.now())) {
            throw new ValidacaoException("A data de nascimento não pode estar no futuro.");
        }
        exigir(p.getSexo(), "o sexo");

        // clínico e tratamento
        exigir(p.getEstagioDoenca(), "o estágio da doença");
        exigir(p.getModalidadeTratamento(), "a modalidade de tratamento");
        p.setOutrasDoencas(textoOpcional(p.getOutrasDoencas(), "Outras doenças"));
        p.setAlergiaIntolerancia(textoOpcional(p.getAlergiaIntolerancia(), "Alergias e intolerâncias"));
        p.setPreferenciasAlimentares(textoOpcional(p.getPreferenciasAlimentares(), "Preferências alimentares"));
        p.setMedicamentos(textoOpcional(p.getMedicamentos(), "Medicamentos"));

        // antropometria
        exigirPositivo(p.getPesoKg(), "o peso", 999.99);
        exigirPositivo(p.getAlturaCm(), "a altura", 999.99);
        exigirData(p.getDataMedicao(), "a data da medição");

        // exame
        exigirPositivo(p.getPotassio(), "o potássio do exame", 999.99);
        exigirPositivo(p.getFosforo(), "o fósforo do exame", 999.99);
        exigirPositivo(p.getTfge(), "a TFGe", 9999.99);
        exigirData(p.getDataExame(), "a data do exame");

        // prescrição
        exigirPositivo(p.getLimiteProteina(), "o limite de proteína", 99999.99);
        exigirPositivo(p.getLimiteSodio(), "o limite de sódio", 999999.99);
        exigirPositivo(p.getLimitePotassio(), "o limite de potássio", 999999.99);
        exigirPositivo(p.getLimiteFosforo(), "o limite de fósforo", 999999.99);
        if (p.getLimiteLiquidos() != null) {
            exigirPositivo(p.getLimiteLiquidos(), "o limite de líquidos", 99999.99);
        }
        exigirData(p.getDataInicioPrescricao(), "a data de início da prescrição");
    }

    private static void exigir(Object valor, String campo) throws ValidacaoException {
        if (valor == null) {
            throw new ValidacaoException("Informe " + campo + ".");
        }
    }

    private static void exigirData(LocalDate data, String campo) throws ValidacaoException {
        exigir(data, campo);
    }

    // campo no formato "o peso"; zero é tratado como não informado; o máximo vem do tamanho das colunas no banco
    private static void exigirPositivo(double valor, String campo, double maximo) throws ValidacaoException {
        String campoMaiusculo = Character.toUpperCase(campo.charAt(0)) + campo.substring(1);
        if (!Double.isFinite(valor)) {
            throw new ValidacaoException("Valor inválido para " + campo + ".");
        }
        if (valor == 0) {
            throw new ValidacaoException("Informe " + campo + ".");
        }
        if (valor < 0) {
            throw new ValidacaoException(campoMaiusculo + " precisa ser maior que zero.");
        }
        if (valor > maximo) {
            throw new ValidacaoException(campoMaiusculo + " está acima do valor máximo permitido.");
        }
    }

    // campo de texto livre: vazio vira null
    private static String textoOpcional(String texto, String campo) throws ValidacaoException {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpo = texto.strip();
        if (limpo.length() > TAMANHO_MAXIMO_TEXTO) {
            throw new ValidacaoException(campo + " pode ter no máximo " + TAMANHO_MAXIMO_TEXTO + " caracteres.");
        }
        return limpo;
    }
}
