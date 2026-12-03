package br.edu.poo.m0043.view;

import br.edu.poo.m0043.dao.AnimalDAO;
import br.edu.poo.m0043.dao.TutorDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Especie;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.util.Leitor;
import br.edu.poo.m0043.util.Validador;

import java.time.LocalDate;
import java.util.List;

// Menu com o CRUD de animais.
public class MenuAnimal {

    private final Leitor leitor;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    public MenuAnimal(Leitor leitor) {
        this.leitor = leitor;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- Animais ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar todos");
            System.out.println("3 - Listar por tutor");
            System.out.println("4 - Buscar por ID");
            System.out.println("5 - Atualizar");
            System.out.println("6 - Excluir");
            System.out.println("0 - Voltar");
            opcao = leitor.lerInteiro("Opção: ");

            // Um erro mostra a mensagem e volta para o menu, sem derrubar o programa.
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> mostrarLista(animalDAO.listar());
                    case 3 -> listarPorTutor();
                    case 4 -> buscar();
                    case 5 -> atualizar();
                    case 6 -> excluir();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (ValidacaoException | DadosException e) {
                System.out.println(e.getMessage());
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        // O tutor vem primeiro: sem ele, não dá para cadastrar o animal.
        Tutor tutor = buscarTutorPeloIdDigitado();
        if (tutor == null) {
            return;
        }

        Animal animal = new Animal();
        animal.setTutor(tutor);
        animal.setNome(leitor.lerValidado("Nome do animal: ", Validador::validarNome));
        animal.setEspecie(lerEspecie());
        animal.setRaca(leitor.lerValidado("Raça (opcional): ", valor -> Validador.validarTamanho(valor, 100, "Raça")));
        animal.setDataNascimento(leitor.lerDataNascimento("Nascimento dd/mm/aaaa (opcional): "));
        animal.setPeso(leitor.lerPeso("Peso em kg (opcional): "));

        animalDAO.inserir(animal);
        System.out.println("Animal cadastrado com o ID " + animal.getId() + ".");
    }

    private void listarPorTutor() {
        Tutor tutor = buscarTutorPeloIdDigitado();
        if (tutor != null) {
            mostrarLista(animalDAO.listarPorTutor(tutor.getId()));
        }
    }

    private void buscar() {
        Animal animal = buscarPeloIdDigitado();
        if (animal != null) {
            System.out.println(animal);
        }
    }

    private void atualizar() {
        Animal animal = buscarPeloIdDigitado();
        if (animal == null) {
            return;
        }

        System.out.println(animal);
        System.out.println("Aperte Enter para manter o valor atual.");
        animal.setNome(leitor.lerAlteracao("Nome", animal.getNome(), Validador::validarNome));
        if (leitor.lerConfirmacao("Trocar a espécie (" + animal.getEspecie() + ")?")) {
            animal.setEspecie(lerEspecie());
        }
        animal.setRaca(leitor.lerAlteracao("Raça", animal.getRaca(), valor -> Validador.validarTamanho(valor, 100, "Raça")));

        // Nas leituras abaixo, null significa que o usuário só apertou Enter.
        LocalDate nascimento = leitor.lerDataNascimento("Novo nascimento dd/mm/aaaa: ");
        if (nascimento != null) {
            animal.setDataNascimento(nascimento);
        }
        Double peso = leitor.lerPeso("Novo peso em kg: ");
        if (peso != null) {
            animal.setPeso(peso);
        }

        if (leitor.lerConfirmacao("Trocar o tutor (" + animal.getTutor().getNome() + ")?")) {
            Tutor tutor = buscarTutorPeloIdDigitado();
            if (tutor == null) {
                System.out.println("O tutor atual foi mantido.");
            } else {
                animal.setTutor(tutor);
            }
        }

        if (animalDAO.atualizar(animal)) {
            System.out.println("Animal atualizado.");
        } else {
            System.out.println("O animal não existe mais.");
        }
    }

    private void excluir() {
        Animal animal = buscarPeloIdDigitado();
        if (animal == null) {
            return;
        }

        System.out.println(animal);
        if (!leitor.lerConfirmacao("As consultas dele também serão excluídas. Confirma?")) {
            System.out.println("Exclusão cancelada.");
        } else if (animalDAO.excluir(animal.getId())) {
            System.out.println("Animal excluído.");
        } else {
            System.out.println("O animal não existe mais.");
        }
    }

    private void mostrarLista(List<Animal> animais) {
        if (animais.isEmpty()) {
            System.out.println("Nenhum animal cadastrado.");
        }
        for (Animal animal : animais) {
            System.out.println(animal);
        }
    }

    // Retorna null, avisando o usuário, se o ID não existir.
    private Animal buscarPeloIdDigitado() {
        Animal animal = animalDAO.buscarPorId(leitor.lerInteiro("ID do animal: "));
        if (animal == null) {
            System.out.println("Animal não encontrado.");
        }
        return animal;
    }

    private Tutor buscarTutorPeloIdDigitado() {
        Tutor tutor = tutorDAO.buscarPorId(leitor.lerInteiro("ID do tutor: "));
        if (tutor == null) {
            System.out.println("Tutor não encontrado. Veja os IDs no menu Tutores.");
        }
        return tutor;
    }

    // Mostra as opções do enum numeradas a partir de 1.
    private Especie lerEspecie() {
        Especie[] especies = Especie.values();
        System.out.println("Espécies:");
        for (int i = 0; i < especies.length; i++) {
            System.out.println("  " + (i + 1) + " - " + especies[i]);
        }

        while (true) {
            int numero = leitor.lerInteiro("Número da espécie: ");
            if (numero >= 1 && numero <= especies.length) {
                return especies[numero - 1];
            }
            System.out.println("  Escolha um número de 1 a " + especies.length + ".");
        }
    }
}
