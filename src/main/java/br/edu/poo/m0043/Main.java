package br.edu.poo.m0043;

import br.edu.poo.m0043.dao.TutorDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Tutor;

public class Main {

    // Fase 2: demonstração do CRUD de Tutor. Será trocada pelo menu na Fase 5.
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();

        try {
            // Criar (dados fictícios)
            Tutor tutor = new Tutor("Maria Exemplo", "529.982.247-25", "(11) 98888-7777");
            tutor.setEmail("maria@exemplo.com");
            tutorDAO.inserir(tutor);
            System.out.println("Cadastrado: " + tutor);

            // Listar
            System.out.println("Lista de tutores:");
            for (Tutor t : tutorDAO.listar()) {
                System.out.println("  " + t);
            }

            // Atualizar e buscar por ID
            tutor.setNome("Maria Exemplo da Silva");
            tutorDAO.atualizar(tutor);
            System.out.println("Atualizado: " + tutorDAO.buscarPorId(tutor.getId()));

            // Excluir
            System.out.println("Excluído: " + tutorDAO.excluir(tutor.getId()));

            // Validação: este CPF tem os dígitos verificadores errados
            tutorDAO.inserir(new Tutor("João Exemplo", "12345678900", "1133334444"));
        } catch (ValidacaoException e) {
            System.out.println("Dado inválido: " + e.getMessage());
        } catch (DadosException e) {
            System.out.println("Erro no banco: " + e.getMessage());
        }
    }
}
