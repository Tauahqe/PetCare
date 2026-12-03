package br.edu.poo.m0043.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Classe responsável por criar as conexões com o MySQL.
public class ConexaoFactory {

    // Lê o arquivo .env. Se ele não existir, usa os valores padrão abaixo.
    private static final Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    // Construtor privado: a classe só tem método estático, não precisa de objeto.
    private ConexaoFactory() {
    }

    // Quem chama deve usar try-with-resources para fechar a conexão.
    public static Connection getConexao() throws SQLException {
        String host = dotenv.get("DB_HOST", "localhost");
        String porta = dotenv.get("DB_PORT", "3306");
        String banco = dotenv.get("DB_NAME", "petcare");
        String usuario = dotenv.get("DB_USER", "root");
        String senha = dotenv.get("DB_PASSWORD", ""); // o banco não usa senha

        String url = "jdbc:mysql://" + host + ":" + porta + "/" + banco;
        return DriverManager.getConnection(url, usuario, senha);
    }
}
