package br.edu.poo.m0043.view;

import br.edu.poo.m0043.util.Leitor;

// Primeiro menu do sistema. Encaminha para os outros menus.
public class MenuPrincipal {

    private final Leitor leitor;
    private final MenuTutor menuTutor;
    private final MenuAnimal menuAnimal;
    private final MenuConsulta menuConsulta;

    public MenuPrincipal(Leitor leitor) {
        this.leitor = leitor;
        this.menuTutor = new MenuTutor(leitor);
        this.menuAnimal = new MenuAnimal(leitor);
        this.menuConsulta = new MenuConsulta(leitor);
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println();
            System.out.println("=== PetCare - Clínica Veterinária ===");
            System.out.println("1 - Tutores");
            System.out.println("2 - Animais");
            System.out.println("3 - Consultas");
            System.out.println("0 - Sair");
            opcao = leitor.lerInteiro("Opção: ");

            switch (opcao) {
                case 1 -> menuTutor.exibir();
                case 2 -> menuAnimal.exibir();
                case 3 -> menuConsulta.exibir();
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }
}
