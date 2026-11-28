package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.Refeicao;
import br.com.nutririm.model.ResumoDia;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso à tabela refeicao.
 */
public class RefeicaoDAO extends DAOBase<Refeicao> {

    private static final String COLUNAS =
            "id_refeicao, id_paciente, descricao, calorias, proteina, sodio, potassio, fosforo, data_hora";

    @Override
    public void salvar(Refeicao refeicao) throws DAOException {
        String sql = "INSERT INTO refeicao (id_paciente, descricao, calorias, proteina, sodio, potassio, fosforo, "
                + "data_hora) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_refeicao";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, refeicao.getIdPaciente());
            preencherValores(ps, 2, refeicao);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    refeicao.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar a refeição", e);
        }
    }

    @Override
    public Refeicao buscarPorId(int id) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM refeicao WHERE id_refeicao = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a refeição", e);
        }
    }

    @Override
    public List<Refeicao> listar() throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM refeicao ORDER BY data_hora";
        List<Refeicao> lista = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as refeições", e);
        }
    }

    // refeições do paciente em um dia, da mais antiga para a mais recente
    public List<Refeicao> listarPorPacienteEData(int idPaciente, LocalDate data) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM refeicao "
                + "WHERE id_paciente = ? AND data_hora >= ? AND data_hora < ? ORDER BY data_hora";
        List<Refeicao> lista = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setObject(2, data.atStartOfDay());
            ps.setObject(3, data.plusDays(1).atStartOfDay());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as refeições do dia", e);
        }
    }

    // quantidade de refeições e calorias do dia
    public ResumoDia resumirDia(int idPaciente, LocalDate data) throws DAOException {
        String sql = "SELECT CAST(data_hora AS DATE) AS dia, COUNT(id_refeicao) AS quantidade, "
                + "SUM(calorias) AS calorias FROM refeicao "
                + "WHERE id_paciente = ? AND data_hora >= ? AND data_hora < ? "
                + "GROUP BY CAST(data_hora AS DATE)";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setObject(2, data.atStartOfDay());
            ps.setObject(3, data.plusDays(1).atStartOfDay());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new ResumoDia(rs.getInt("quantidade"), rs.getDouble("calorias")) : ResumoDia.vazio();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao resumir as refeições do dia", e);
        }
    }

    @Override
    public void atualizar(Refeicao refeicao) throws DAOException {
        String sql = "UPDATE refeicao SET descricao = ?, calorias = ?, proteina = ?, sodio = ?, potassio = ?, "
                + "fosforo = ?, data_hora = ? WHERE id_refeicao = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            int proximo = preencherValores(ps, 1, refeicao);
            ps.setInt(proximo, refeicao.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a refeição", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM refeicao WHERE id_refeicao = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a refeição", e);
        }
    }

    // da descrição até a data/hora (mesma ordem no INSERT e no UPDATE); devolve o próximo índice livre
    private int preencherValores(PreparedStatement ps, int i, Refeicao r) throws SQLException {
        ps.setString(i++, r.getDescricao());
        ps.setDouble(i++, r.getCalorias());
        ps.setDouble(i++, r.getProteina());
        ps.setDouble(i++, r.getSodio());
        ps.setDouble(i++, r.getPotassio());
        ps.setDouble(i++, r.getFosforo());
        ps.setObject(i++, r.getDataHora());
        return i;
    }

    @Override
    protected Refeicao mapear(ResultSet rs) throws SQLException {
        return new Refeicao(
                rs.getInt("id_refeicao"),
                rs.getInt("id_paciente"),
                rs.getString("descricao"),
                rs.getDouble("calorias"),
                rs.getDouble("proteina"),
                rs.getDouble("sodio"),
                rs.getDouble("potassio"),
                rs.getDouble("fosforo"),
                rs.getObject("data_hora", LocalDateTime.class));
    }
}
