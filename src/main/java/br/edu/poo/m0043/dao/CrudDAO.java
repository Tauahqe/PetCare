package br.edu.poo.m0043.dao;

import java.util.List;

// Operações básicas que todo DAO com CRUD completo precisa ter.
// O T é trocado pela classe do modelo, por exemplo: CrudDAO<Tutor>.
public interface CrudDAO<T> {

    void inserir(T objeto);

    List<T> listar();

    // Retorna null se não encontrar.
    T buscarPorId(int id);

    // Retorna false se o ID não existir.
    boolean atualizar(T objeto);

    // Retorna false se o ID não existir.
    boolean excluir(int id);
}
