package br.edu.poo.m0043;

import br.edu.poo.m0043.dao.AnimalDAO;
import br.edu.poo.m0043.dao.TutorDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Especie;
import br.edu.poo.m0043.model.Tutor;

import java.time.LocalDate;

public class Main {

    // Fase 3: demonstração do CRUD de Animal. Será trocada pelo menu na Fase 5.
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();
        AnimalDAO animalDAO = new AnimalDAO();

        try {
            // Todo animal precisa de um tutor já cadastrado (dados fictícios)
            Tutor tutor = new Tutor("Maria Exemplo", "529.982.247-25", "(11) 98888-7777");
            tutorDAO.inserir(tutor);

            // Criar
            Animal animal = new Animal("Rex", Especie.CACHORRO, tutor);
            animal.setRaca("Vira-lata");
            animal.setDataNascimento(LocalDate.of(2020, 5, 10));
            animal.setPeso(12.5);
            animalDAO.inserir(animal);
            System.out.println("Cadastrado: " + animal);

            // Listar por tutor
            System.out.println("Animais de " + tutor.getNome() + ":");
            for (Animal a : animalDAO.listarPorTutor(tutor.getId())) {
                System.out.println("  " + a);
            }

            // Atualizar e buscar por ID
            animal.setPeso(13.2);
            animalDAO.atualizar(animal);
            System.out.println("Atualizado: " + animalDAO.buscarPorId(animal.getId()));

            // O banco não deixa excluir um tutor que ainda tem animais
            try {
                tutorDAO.excluir(tutor.getId());
            } catch (DadosException e) {
                System.out.println("Bloqueado: " + e.getMessage());
            }

            // Excluir primeiro o animal e depois o tutor
            System.out.println("Animal excluído: " + animalDAO.excluir(animal.getId()));
            System.out.println("Tutor excluído: " + tutorDAO.excluir(tutor.getId()));

            // Verificação: o tutor acabou de ser excluído, então não pode receber animais
            animalDAO.inserir(new Animal("Mia", Especie.GATO, tutor));
        } catch (ValidacaoException e) {
            System.out.println("Dado inválido: " + e.getMessage());
        } catch (DadosException e) {
            System.out.println("Erro no banco: " + e.getMessage());
        }
    }
}
