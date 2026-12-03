package br.edu.poo.m0043.view;

import br.edu.poo.m0043.dao.AnimalDAO;
import br.edu.poo.m0043.dao.ConsultaDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Consulta;
import br.edu.poo.m0043.util.Leitor;
import br.edu.poo.m0043.util.Validador;

import java.util.List;

// Menu para registrar e listar consultas.
public class MenuConsulta {

    private final Leitor leitor;
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();

    public MenuConsulta(Leitor leitor) {
        this.leitor = leitor;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- Consultas ---");
            System.out.println("1 - Registrar");
            System.out.println("2 - Listar todas");
            System.out.println("3 - Listar por animal");
            System.out.println("0 - Voltar");
            opcao = leitor.lerInteiro("Opção: ");

            // Um erro mostra a mensagem e volta para o menu, sem derrubar o programa.
            try {
                switch (opcao) {
                    case 1 -> registrar();
                    case 2 -> mostrarLista(consultaDAO.listar());
                    case 3 -> listarPorAnimal();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (ValidacaoException | DadosException e) {
                System.out.println(e.getMessage());
            }
        } while (opcao != 0);
    }

    private void registrar() {
        // O animal vem primeiro: sem ele, não dá para registrar a consulta.
        Animal animal = buscarAnimalPeloIdDigitado();
        if (animal == null) {
            return;
        }

        System.out.println("Animal: " + animal.getNome() + " | Tutor: " + animal.getTutor().getNome());
        Consulta consulta = new Consulta();
        consulta.setAnimal(animal);
        consulta.setDataHora(leitor.lerDataHora("Data e hora dd/mm/aaaa hh:mm (Enter para agora): "));
        consulta.setMotivo(leitor.lerValidado("Motivo: ", valor -> Validador.validarTextoObrigatorio(valor, 255, "Motivo")));
        consulta.setDiagnostico(leitor.lerValidado("Diagnóstico (opcional): ",
                valor -> Validador.validarTamanho(valor, 500, "Diagnóstico")));
        consulta.setValor(leitor.lerValor("Valor em R$ (opcional): "));

        consultaDAO.registrar(consulta);
        System.out.println("Consulta registrada com o ID " + consulta.getId() + ".");
    }

    private void listarPorAnimal() {
        Animal animal = buscarAnimalPeloIdDigitado();
        if (animal != null) {
            mostrarLista(consultaDAO.listarPorAnimal(animal.getId()));
        }
    }

    private void mostrarLista(List<Consulta> consultas) {
        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta registrada.");
        }
        for (Consulta consulta : consultas) {
            System.out.println(consulta);
        }
    }

    // Retorna null, avisando o usuário, se o ID não existir.
    private Animal buscarAnimalPeloIdDigitado() {
        Animal animal = animalDAO.buscarPorId(leitor.lerInteiro("ID do animal: "));
        if (animal == null) {
            System.out.println("Animal não encontrado. Veja os IDs no menu Animais.");
        }
        return animal;
    }
}
