package br.com.nutririm.config;

import br.com.nutririm.exception.DAOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexão com o PostgreSQL (Singleton).
 * O sistema inteiro usa a mesma conexão, então os DAOs não devem fechá-la,
 * só os PreparedStatement e ResultSet.
 */
public final class ConexaoBD {

    private static final int TIMEOUT_VALIDACAO_SEGUNDOS = 2;

    private static ConexaoBD instancia;

    private final String url;
    private final String usuario;
    private final String senha;
    private Connection conexao;

    private ConexaoBD() {
        this.url = Ambiente.obter("DB_URL");
        this.usuario = Ambiente.obter("DB_USER");
        this.senha = Ambiente.obter("DB_PASSWORD");
    }

    public static synchronized ConexaoBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoBD();
        }
        return instancia;
    }

    // abre a conexão na primeira vez e reabre se ela tiver caído (o Neon derruba conexões paradas)
    public synchronized Connection getConexao() throws DAOException {
        try {
            if (conexao == null || !conexao.isValid(TIMEOUT_VALIDACAO_SEGUNDOS)) {
                conexao = DriverManager.getConnection(url, usuario, senha);
            }
            return conexao;
        } catch (SQLException e) {
            throw new DAOException("Não foi possível conectar ao banco de dados", e);
        }
    }

    // chamado ao fechar o programa; não faz nada se a conexão nunca foi aberta
    public static synchronized void encerrar() {
        if (instancia == null || instancia.conexao == null) {
            return;
        }
        try {
            instancia.conexao.close();
        } catch (SQLException e) {
            System.err.println("Erro ao fechar a conexão: " + e.getMessage());
        } finally {
            instancia.conexao = null;
        }
    }
}
