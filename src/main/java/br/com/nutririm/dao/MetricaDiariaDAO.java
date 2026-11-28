package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.ConsumoNutriente;
import br.com.nutririm.model.MetricaDiaria;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso à tabela metrica_diaria (uma linha por paciente por dia).
 */
public class MetricaDiariaDAO extends DAOBase<MetricaDiaria> {

    private static final String COLUNAS =
            "id_metrica, id_paciente, data, total_proteina, total_sodio, total_potassio, total_fosforo";

    @Override
    public void salvar(MetricaDiaria metrica) throws DAOException {
        String sql = "INSERT INTO metrica_diaria (id_paciente, data, total_proteina, total_sodio, total_potassio, "
                + "total_fosforo) VALUES (?, ?, ?, ?, ?, ?) RETURNING id_metrica";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, metrica.getIdPaciente());
            ps.setObject(2, metrica.getData());
            preencherTotais(ps, 3, metrica);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    metrica.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar a métrica diária", e);
        }
    }

    /**
     * Soma as refeições do paciente no dia e grava o resultado na métrica daquele dia
     * (cria a linha se não existir, senão atualiza). Devolve a métrica atualizada.
     */
    public MetricaDiaria recalcularDoDia(int idPaciente, LocalDate data) throws DAOException {
        String sql = "INSERT INTO metrica_diaria (id_paciente, data, total_proteina, total_sodio, total_potassio, "
                + "total_fosforo) "
                + "SELECT ?, ?, COALESCE(SUM(proteina), 0), COALESCE(SUM(sodio), 0), "
                + "COALESCE(SUM(potassio), 0), COALESCE(SUM(fosforo), 0) "
                + "FROM refeicao WHERE id_paciente = ? AND data_hora >= ? AND data_hora < ? "
                + "ON CONFLICT (id_paciente, data) DO UPDATE SET "
                + "total_proteina = EXCLUDED.total_proteina, total_sodio = EXCLUDED.total_sodio, "
                + "total_potassio = EXCLUDED.total_potassio, total_fosforo = EXCLUDED.total_fosforo "
                + "RETURNING " + COLUNAS;
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setObject(2, data);
            ps.setInt(3, idPaciente);
            ps.setObject(4, data.atStartOfDay());
            ps.setObject(5, data.plusDays(1).atStartOfDay());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapear(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao recalcular a métrica do dia", e);
        }
    }

    // totais do dia ao lado dos limites atuais da prescrição do paciente
    public List<ConsumoNutriente> compararComPrescricao(int idPaciente, LocalDate data) throws DAOException {
        String sql = "SELECT m.total_proteina, m.total_sodio, m.total_potassio, m.total_fosforo, "
                + "p.limite_proteina, p.limite_sodio, p.limite_potassio, p.limite_fosforo "
                + "FROM metrica_diaria m "
                + "INNER JOIN paciente p ON p.id_paciente = m.id_paciente "
                + "WHERE m.id_paciente = ? AND m.data = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setObject(2, data);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return List.of();
                }
                return List.of(
                        new ConsumoNutriente("Proteína", "g", rs.getDouble("total_proteina"), rs.getDouble("limite_proteina")),
                        new ConsumoNutriente("Sódio", "mg", rs.getDouble("total_sodio"), rs.getDouble("limite_sodio")),
                        new ConsumoNutriente("Potássio", "mg", rs.getDouble("total_potassio"), rs.getDouble("limite_potassio")),
                        new ConsumoNutriente("Fósforo", "mg", rs.getDouble("total_fosforo"), rs.getDouble("limite_fosforo")));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao comparar o consumo com a prescrição", e);
        }
    }

    public MetricaDiaria buscarPorPacienteEData(int idPaciente, LocalDate data) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM metrica_diaria WHERE id_paciente = ? AND data = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setObject(2, data);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a métrica do dia", e);
        }
    }

    @Override
    public MetricaDiaria buscarPorId(int id) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM metrica_diaria WHERE id_metrica = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a métrica", e);
        }
    }

    @Override
    public List<MetricaDiaria> listar() throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM metrica_diaria ORDER BY data";
        List<MetricaDiaria> lista = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as métricas", e);
        }
    }

    @Override
    public void atualizar(MetricaDiaria metrica) throws DAOException {
        String sql = "UPDATE metrica_diaria SET total_proteina = ?, total_sodio = ?, total_potassio = ?, "
                + "total_fosforo = ? WHERE id_metrica = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            int proximo = preencherTotais(ps, 1, metrica);
            ps.setInt(proximo, metrica.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a métrica", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM metrica_diaria WHERE id_metrica = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a métrica", e);
        }
    }

    private int preencherTotais(PreparedStatement ps, int i, MetricaDiaria m) throws SQLException {
        ps.setDouble(i++, m.getTotalProteina());
        ps.setDouble(i++, m.getTotalSodio());
        ps.setDouble(i++, m.getTotalPotassio());
        ps.setDouble(i++, m.getTotalFosforo());
        return i;
    }

    @Override
    protected MetricaDiaria mapear(ResultSet rs) throws SQLException {
        return new MetricaDiaria(
                rs.getInt("id_metrica"),
                rs.getInt("id_paciente"),
                rs.getObject("data", LocalDate.class),
                rs.getDouble("total_proteina"),
                rs.getDouble("total_sodio"),
                rs.getDouble("total_potassio"),
                rs.getDouble("total_fosforo"));
    }
}
