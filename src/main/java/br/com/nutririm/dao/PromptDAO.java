package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.Prompt;
import br.com.nutririm.model.TipoPrompt;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso à tabela prompt, que guarda as mensagens enviadas ao chatbot para análise da equipe.
 */
public class PromptDAO extends DAOBase<Prompt> {

    private static final String COLUNAS =
            "id, id_paciente, data_horario, tipo, prompt_usuario, resposta_modelo";

    @Override
    public void salvar(Prompt prompt) throws DAOException {
        String sql = "INSERT INTO prompt (id_paciente, data_horario, tipo, prompt_usuario, resposta_modelo) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, prompt.getIdPaciente());
            preencherValores(ps, 2, prompt);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    prompt.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar o prompt", e);
        }
    }

    @Override
    public Prompt buscarPorId(int id) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM prompt WHERE id = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o prompt", e);
        }
    }

    @Override
    public List<Prompt> listar() throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM prompt ORDER BY data_horario";
        List<Prompt> lista = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os prompts", e);
        }
    }

    @Override
    public void atualizar(Prompt prompt) throws DAOException {
        String sql = "UPDATE prompt SET data_horario = ?, tipo = ?, prompt_usuario = ?, resposta_modelo = ? "
                + "WHERE id = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            int proximo = preencherValores(ps, 1, prompt);
            ps.setInt(proximo, prompt.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o prompt", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM prompt WHERE id = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir o prompt", e);
        }
    }

    // da data/hora até a resposta (mesma ordem no INSERT e no UPDATE); devolve o próximo índice livre
    private int preencherValores(PreparedStatement ps, int i, Prompt p) throws SQLException {
        ps.setObject(i++, p.getDataHorario());
        ps.setString(i++, p.getTipo().getCodigo());
        ps.setString(i++, p.getPromptUsuario());
        ps.setString(i++, p.getRespostaModelo());
        return i;
    }

    @Override
    protected Prompt mapear(ResultSet rs) throws SQLException {
        return new Prompt(
                rs.getInt("id"),
                rs.getInt("id_paciente"),
                rs.getObject("data_horario", LocalDateTime.class),
                TipoPrompt.fromCodigo(rs.getString("tipo")),
                rs.getString("prompt_usuario"),
                rs.getString("resposta_modelo"));
    }
}
