package br.edu.poo.m0043;

import br.edu.poo.m0043.util.Leitor;
import br.edu.poo.m0043.view.MenuPrincipal;

import java.util.NoSuchElementException;

public class Main {

    public static void main(String[] args) {
        try {
            new MenuPrincipal(new Leitor()).exibir();
        } catch (NoSuchElementException e) {
            // Acontece se o terminal fechar a entrada de dados (Ctrl+Z ou Ctrl+D).
            System.out.println();
            System.out.println("Entrada encerrada. Até logo!");
        }
    }
}
