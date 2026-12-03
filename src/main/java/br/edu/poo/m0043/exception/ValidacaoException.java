package br.edu.poo.m0043.exception;

// Lançada quando o usuário informa um dado inválido.
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
