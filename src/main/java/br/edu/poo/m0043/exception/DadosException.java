package br.edu.poo.m0043.exception;

// Lançada quando ocorre um erro ao acessar o banco de dados.
public class DadosException extends RuntimeException {

    // A causa guarda o erro original (SQLException), útil para investigar o problema.
    public DadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
