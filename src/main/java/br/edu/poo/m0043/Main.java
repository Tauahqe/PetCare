package br.edu.poo.m0043;

import br.edu.poo.m0043.config.ConexaoFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    // Fase 1: apenas testa a conexão com o banco.
    public static void main(String[] args) {
        try (Connection conexao = ConexaoFactory.getConexao()) {
            System.out.println("Conexão com o MySQL realizada com sucesso!");
            System.out.println("Banco em uso: " + conexao.getCatalog());
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao banco de dados.");
            System.out.println("Verifique se o MySQL está ligado, se o sql/schema.sql foi executado e se o .env está correto.");
            System.out.println("Detalhe: " + e.getMessage());
        }
    }
}
