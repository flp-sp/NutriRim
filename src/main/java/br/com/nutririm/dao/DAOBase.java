package br.com.nutririm.dao;

import br.com.nutririm.config.ConexaoBD;
import br.com.nutririm.exception.DAOException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Parte comum dos DAOs: pegar a conexão e converter uma linha do ResultSet em objeto.
 */
public abstract class DAOBase<T> implements DAO<T> {

    // a conexão é compartilhada (ConexaoBD), então não fechar aqui
    protected Connection conexao() throws DAOException {
        return ConexaoBD.getInstancia().getConexao();
    }

    // monta o objeto a partir da linha atual do ResultSet
    protected abstract T mapear(ResultSet rs) throws SQLException;
}
