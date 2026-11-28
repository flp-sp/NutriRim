package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;
import br.com.nutririm.model.EstagioDoenca;
import br.com.nutririm.model.ModalidadeTratamento;
import br.com.nutririm.model.Paciente;
import br.com.nutririm.model.Sexo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Acesso à tabela paciente.
 */
public class PacienteDAO extends DAOBase<Paciente> {

    private static final String COLUNAS = "id_paciente, id_nutricionista, login, nome_completo, data_nascimento, "
            + "sexo, senha_hash, estagio_doenca, modalidade_tratamento, outras_doencas, alergia_intolerancia, "
            + "preferencias_alimentares, medicamentos, peso_kg, altura_cm, data_medicao, potassio, fosforo, tfge, "
            + "data_exame, limite_proteina, limite_sodio, limite_potassio, limite_fosforo, limite_liquidos, "
            + "data_inicio_prescricao";

    @Override
    public void salvar(Paciente paciente) throws DAOException {
        String sql = "INSERT INTO paciente (id_nutricionista, login, nome_completo, data_nascimento, sexo, senha_hash, "
                + "estagio_doenca, modalidade_tratamento, outras_doencas, alergia_intolerancia, "
                + "preferencias_alimentares, medicamentos, peso_kg, altura_cm, data_medicao, potassio, fosforo, tfge, "
                + "data_exame, limite_proteina, limite_sodio, limite_potassio, limite_fosforo, limite_liquidos, "
                + "data_inicio_prescricao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_paciente";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, paciente.getIdNutricionista());
            ps.setString(2, paciente.getLogin());
            ps.setString(3, paciente.getNome());
            ps.setObject(4, paciente.getDataNascimento());
            ps.setString(5, paciente.getSexo().name());
            ps.setString(6, paciente.getSenhaHash());
            preencherDadosClinicos(ps, 7, paciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    paciente.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar o paciente", e);
        }
    }

    @Override
    public Paciente buscarPorId(int id) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM paciente WHERE id_paciente = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o paciente", e);
        }
    }

    @Override
    public List<Paciente> listar() throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM paciente ORDER BY nome_completo";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            return listar(ps);
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os pacientes", e);
        }
    }

    public List<Paciente> listarPorNutricionista(int idNutricionista) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM paciente WHERE id_nutricionista = ? ORDER BY nome_completo";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, idNutricionista);
            return listar(ps);
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os pacientes do nutricionista", e);
        }
    }

    // usado no login do paciente; não diferencia maiúsculas
    public Paciente buscarPorLogin(String login) throws DAOException {
        String sql = "SELECT " + COLUNAS + " FROM paciente WHERE lower(login) = lower(?)";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o paciente pelo login", e);
        }
    }

    // logins já usados que começam com a base (ex.: AlbertoSantos, AlbertoSantos001...), sem diferenciar maiúsculas
    public Set<String> buscarLoginsComBase(String base) throws DAOException {
        String sql = "SELECT login FROM paciente WHERE lower(login) LIKE lower(?) ESCAPE '\\'";
        String padrao = base.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        Set<String> logins = new HashSet<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, padrao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logins.add(rs.getString(1));
                }
            }
            return logins;
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar os logins existentes", e);
        }
    }

    @Override
    public void atualizar(Paciente paciente) throws DAOException {
        String sql = "UPDATE paciente SET nome_completo = ?, data_nascimento = ?, sexo = ?, "
                + "estagio_doenca = ?, modalidade_tratamento = ?, outras_doencas = ?, alergia_intolerancia = ?, "
                + "preferencias_alimentares = ?, medicamentos = ?, peso_kg = ?, altura_cm = ?, data_medicao = ?, "
                + "potassio = ?, fosforo = ?, tfge = ?, data_exame = ?, limite_proteina = ?, limite_sodio = ?, "
                + "limite_potassio = ?, limite_fosforo = ?, limite_liquidos = ?, data_inicio_prescricao = ? "
                + "WHERE id_paciente = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setString(1, paciente.getNome());
            ps.setObject(2, paciente.getDataNascimento());
            ps.setString(3, paciente.getSexo().name());
            int proximo = preencherDadosClinicos(ps, 4, paciente);
            ps.setInt(proximo, paciente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o paciente", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM paciente WHERE id_paciente = ?";
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir o paciente", e);
        }
    }

    // preenche do estágio até a data da prescrição (mesma ordem no INSERT e no UPDATE); devolve o próximo índice livre
    private int preencherDadosClinicos(PreparedStatement ps, int i, Paciente p) throws SQLException {
        ps.setString(i++, p.getEstagioDoenca().getCodigo());
        ps.setString(i++, p.getModalidadeTratamento().name());
        ps.setString(i++, p.getOutrasDoencas());
        ps.setString(i++, p.getAlergiaIntolerancia());
        ps.setString(i++, p.getPreferenciasAlimentares());
        ps.setString(i++, p.getMedicamentos());
        ps.setDouble(i++, p.getPesoKg());
        ps.setDouble(i++, p.getAlturaCm());
        ps.setObject(i++, p.getDataMedicao());
        ps.setDouble(i++, p.getPotassio());
        ps.setDouble(i++, p.getFosforo());
        ps.setDouble(i++, p.getTfge());
        ps.setObject(i++, p.getDataExame());
        ps.setDouble(i++, p.getLimiteProteina());
        ps.setDouble(i++, p.getLimiteSodio());
        ps.setDouble(i++, p.getLimitePotassio());
        ps.setDouble(i++, p.getLimiteFosforo());
        if (p.getLimiteLiquidos() == null) {
            ps.setNull(i++, Types.NUMERIC);
        } else {
            ps.setDouble(i++, p.getLimiteLiquidos());
        }
        ps.setObject(i++, p.getDataInicioPrescricao());
        return i;
    }

    private List<Paciente> listar(PreparedStatement ps) throws SQLException {
        List<Paciente> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    protected Paciente mapear(ResultSet rs) throws SQLException {
        Paciente p = new Paciente(
                rs.getInt("id_nutricionista"),
                rs.getString("nome_completo"),
                rs.getObject("data_nascimento", LocalDate.class),
                Sexo.valueOf(rs.getString("sexo")));
        p.setId(rs.getInt("id_paciente"));
        p.setLogin(rs.getString("login"));
        p.setSenhaHash(rs.getString("senha_hash"));

        p.setEstagioDoenca(EstagioDoenca.fromCodigo(rs.getString("estagio_doenca")));
        p.setModalidadeTratamento(ModalidadeTratamento.valueOf(rs.getString("modalidade_tratamento")));
        p.setOutrasDoencas(rs.getString("outras_doencas"));
        p.setAlergiaIntolerancia(rs.getString("alergia_intolerancia"));
        p.setPreferenciasAlimentares(rs.getString("preferencias_alimentares"));
        p.setMedicamentos(rs.getString("medicamentos"));

        p.setPesoKg(rs.getDouble("peso_kg"));
        p.setAlturaCm(rs.getDouble("altura_cm"));
        p.setDataMedicao(rs.getObject("data_medicao", LocalDate.class));

        p.setPotassio(rs.getDouble("potassio"));
        p.setFosforo(rs.getDouble("fosforo"));
        p.setTfge(rs.getDouble("tfge"));
        p.setDataExame(rs.getObject("data_exame", LocalDate.class));

        p.setLimiteProteina(rs.getDouble("limite_proteina"));
        p.setLimiteSodio(rs.getDouble("limite_sodio"));
        p.setLimitePotassio(rs.getDouble("limite_potassio"));
        p.setLimiteFosforo(rs.getDouble("limite_fosforo"));
        double liquidos = rs.getDouble("limite_liquidos");
        p.setLimiteLiquidos(rs.wasNull() ? null : liquidos);
        p.setDataInicioPrescricao(rs.getObject("data_inicio_prescricao", LocalDate.class));
        return p;
    }
}
