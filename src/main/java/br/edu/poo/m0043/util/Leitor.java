package br.edu.poo.m0043.util;

import br.edu.poo.m0043.exception.ValidacaoException;

import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;
import java.util.function.Consumer;

// Lê os dados digitados. Se a entrada for inválida, mostra a mensagem e pede de novo.
public class Leitor {

    // STRICT recusa datas que não existem, como 31/02/2024.
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;

    public Leitor() {
        // Usa a codificação do terminal para ler os acentos corretamente.
        Charset codificacao = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        this.scanner = new Scanner(System.in, codificacao);
    }

    // Todas as leituras passam por aqui, sempre com nextLine().
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    // Repete a pergunta até o texto passar na validação.
    // O Consumer recebe um método do Validador, por exemplo: Validador::validarCpf
    public String lerValidado(String mensagem, Consumer<String> validacao) {
        while (true) {
            String texto = lerTexto(mensagem);
            try {
                validacao.accept(texto);
                return texto;
            } catch (ValidacaoException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    // Usado nas atualizações: mostra o valor atual e o mantém se o usuário só apertar Enter.
    public String lerAlteracao(String campo, String atual, Consumer<String> validacao) {
        while (true) {
            String texto = lerTexto(campo + " [" + (atual == null ? "-" : atual) + "]: ");
            if (texto.isEmpty()) {
                return atual;
            }
            try {
                validacao.accept(texto);
                return texto;
            } catch (ValidacaoException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    public int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número inteiro.");
            }
        }
    }

    // Retorna null se o usuário só apertar Enter.
    public Double lerPeso(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                // Aceita vírgula ou ponto: 12,5 ou 12.5
                Double peso = Double.parseDouble(texto.replace(',', '.'));
                Validador.validarPeso(peso);
                return peso;
            } catch (NumberFormatException e) {
                System.out.println("  Peso inválido. Exemplo: 12,5");
            } catch (ValidacaoException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    // Retorna null se o usuário só apertar Enter.
    public LocalDate lerDataNascimento(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                LocalDate data = LocalDate.parse(texto, FORMATO_DATA);
                Validador.validarDataNascimento(data);
                return data;
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use o formato dd/mm/aaaa.");
            } catch (ValidacaoException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    public boolean lerConfirmacao(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem + " (S/N): ");
            if (texto.equalsIgnoreCase("S")) {
                return true;
            }
            if (texto.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("  Digite S para sim ou N para não.");
        }
    }
}
