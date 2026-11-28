package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.Nutricionista;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso à tabela nutricionista.
 */
public class NutricionistaDAO extends DAOBase<Nutricionista> {

    private static final String COLUNAS = "id_nutricionista, nome, email, senha_hash";

    @Override
    public void salvar(Nutricionista nutricionista) throws DAOException {
        String sql = "INSERT INTO nutricionista (nome, email, senha_hash) VALUES (?, ?, ?) RETURNING id_nutricionista";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, nutricionista.getNome());
            ps.setString(2, nutricionista.getEmail());
            ps.setString(3, nutricionista.getSenhaHash());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nutricionista.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar o nutricionista", e);
        }
    }

    @Override
    public Nutricionista buscarPorId(int id) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM nutricionista WHERE id_nutricionista = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o nutricionista", e);
        }
    }

    // o e-mail já chega em minúsculas (o service normaliza antes)
    public Nutricionista buscarPorEmail(String email) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM nutricionista WHERE email = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o nutricionista pelo e-mail", e);
        }
    }

    @Override
    public List<Nutricionista> listar() throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM nutricionista ORDER BY nome";
        List<Nutricionista> lista = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os nutricionistas", e);
        }
    }

    @Override
    public void atualizar(Nutricionista nutricionista) throws DAOException {
        String sql = "UPDATE nutricionista SET nome = ?, email = ?, senha_hash = ? WHERE id_nutricionista = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, nutricionista.getNome());
            ps.setString(2, nutricionista.getEmail());
            ps.setString(3, nutricionista.getSenhaHash());
            ps.setInt(4, nutricionista.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o nutricionista", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM nutricionista WHERE id_nutricionista = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir o nutricionista", e);
        }
    }

    @Override
    protected Nutricionista mapear(ResultSet rs) throws SQLException {
        return new Nutricionista(
                rs.getInt("id_nutricionista"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha_hash"));
    }
}
