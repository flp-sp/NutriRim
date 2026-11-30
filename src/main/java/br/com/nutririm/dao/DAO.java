package br.com.nutririm.dao;

import br.com.nutririm.exception.DAOException;

import java.util.List;

/**
 * Operações básicas de banco para uma entidade do tipo T.
 *
 * @param <T> classe do model (Nutricionista, Paciente, Refeicao, MetricaDiaria ou Prompt)
 */
public interface DAO<T> {

    void salvar(T entidade) throws DAOException;

    T buscarPorId(int id) throws DAOException;

    List<T> listar() throws DAOException;

    void atualizar(T entidade) throws DAOException;

    void excluir(int id) throws DAOException;
}
