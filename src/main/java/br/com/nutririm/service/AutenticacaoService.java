package br.com.nutririm.service;

import br.com.nutririm.dao.NutricionistaDAO;
import br.com.nutririm.dao.PacienteDAO;
import br.com.nutririm.exception.DAOException;
import br.com.nutririm.exception.ValidacaoException;
import br.com.nutririm.model.Nutricionista;
import br.com.nutririm.model.Paciente;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Cadastro e login dos usuários.
 */
public class AutenticacaoService {

    private static final int TAMANHO_MINIMO_SENHA = 8;
    private static final int TAMANHO_MAXIMO_NOME = 100;    // colunas nome e email da tabela nutricionista
    private static final int TAMANHO_MAXIMO_EMAIL = 100;
    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final NutricionistaDAO nutricionistaDAO;
    private final PacienteDAO pacienteDAO;
    private final SenhaService senhaService;

    public AutenticacaoService() {
        this(new NutricionistaDAO(), new PacienteDAO(), new SenhaService());
    }

    public AutenticacaoService(NutricionistaDAO nutricionistaDAO, PacienteDAO pacienteDAO, SenhaService senhaService) {
        this.nutricionistaDAO = nutricionistaDAO;
        this.pacienteDAO = pacienteDAO;
        this.senhaService = senhaService;
    }

    public Nutricionista cadastrarNutricionista(String nome, String email, String senha)
            throws ValidacaoException, DAOException {
        String nomeLimpo = limpar(nome);
        String emailLimpo = normalizarEmail(email);

        if (nomeLimpo.isEmpty()) {
            throw new ValidacaoException("Informe o nome completo.");
        }
        if (nomeLimpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new ValidacaoException("O nome pode ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        validarEmail(emailLimpo);
        validarSenha(senha);
        if (nutricionistaDAO.buscarPorEmail(emailLimpo) != null) {
            throw new ValidacaoException("Já existe uma conta com este e-mail.");
        }

        Nutricionista nutricionista = new Nutricionista(nomeLimpo, emailLimpo);
        nutricionista.setSenhaHash(senhaService.gerarHash(senha));
        try {
            nutricionistaDAO.salvar(nutricionista);
        } catch (DAOException e) {
            // outro cadastro com o mesmo e-mail entrou entre a verificação acima e o INSERT
            if (e.violouUnicidade()) {
                throw new ValidacaoException("Já existe uma conta com este e-mail.");
            }
            throw e;
        }
        return nutricionista;
    }

    // confere e-mail e senha e, se estiverem certos, abre a sessão
    public Nutricionista entrarNutricionista(String email, String senha) throws ValidacaoException, DAOException {
        String emailLimpo = normalizarEmail(email);
        if (emailLimpo.isEmpty() || senha == null || senha.isEmpty()) {
            throw new ValidacaoException("Informe o e-mail e a senha.");
        }

        Nutricionista nutricionista = nutricionistaDAO.buscarPorEmail(emailLimpo);
        // mesma mensagem (e mesmo tempo de resposta) para e-mail inexistente e senha errada,
        // para não revelar quais e-mails têm conta
        String hash = nutricionista == null ? null : nutricionista.getSenhaHash();
        if (!senhaService.verificar(senha, hash) || nutricionista == null) {
            throw new ValidacaoException("E-mail ou senha incorretos.");
        }

        Sessao.getInstancia().iniciar(nutricionista);
        return nutricionista;
    }

    // login gerado no cadastro (sem diferenciar maiúsculas) e a senha de 8 letras
    public Paciente entrarPaciente(String login, String senha) throws ValidacaoException, DAOException {
        String loginLimpo = limpar(login);
        if (loginLimpo.isEmpty() || senha == null || senha.isEmpty()) {
            throw new ValidacaoException("Informe o login e a senha.");
        }

        Paciente paciente = pacienteDAO.buscarPorLogin(loginLimpo);
        String hash = paciente == null ? null : paciente.getSenhaHash();
        if (!senhaService.verificar(senha, hash) || paciente == null) {
            throw new ValidacaoException("Login ou senha incorretos.");
        }

        Sessao.getInstancia().iniciar(paciente);
        return paciente;
    }

    public void sair() {
        Sessao.getInstancia().encerrar();
    }

    // mínimo de 8 caracteres, com pelo menos uma letra e um número
    static void validarSenha(String senha) throws ValidacaoException {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new ValidacaoException("A senha precisa ter no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        boolean temLetra = senha.chars().anyMatch(Character::isLetter);
        boolean temNumero = senha.chars().anyMatch(Character::isDigit);
        if (!temLetra || !temNumero) {
            throw new ValidacaoException("A senha precisa ter letras e números.");
        }
    }

    static void validarEmail(String email) throws ValidacaoException {
        if (email.isEmpty()) {
            throw new ValidacaoException("Informe o e-mail.");
        }
        if (email.length() > TAMANHO_MAXIMO_EMAIL) {
            throw new ValidacaoException("O e-mail pode ter no máximo " + TAMANHO_MAXIMO_EMAIL + " caracteres.");
        }
        if (!FORMATO_EMAIL.matcher(email).matches()) {
            throw new ValidacaoException("E-mail inválido.");
        }
    }

    // e-mail sem espaços e em minúsculas, para Ana@x.com e ana@x.com serem a mesma conta
    static String normalizarEmail(String email) {
        return limpar(email).toLowerCase(Locale.ROOT);
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.strip();
    }
}
