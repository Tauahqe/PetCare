package br.edu.poo.m0043.exception;

// Lançada quando ocorre um erro ao acessar o banco de dados ou a API externa.
public class DadosException extends RuntimeException {

    public DadosException(String mensagem) {
        super(mensagem);
    }

    // A causa guarda o erro original (ex.: SQLException), útil para investigar o problema.
    public DadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
