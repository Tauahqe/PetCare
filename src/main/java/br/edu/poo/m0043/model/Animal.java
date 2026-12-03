package br.edu.poo.m0043.model;

import br.edu.poo.m0043.util.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Paciente da clínica. Cada animal pertence a um tutor.
public class Animal {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private String nome;
    private Especie especie;
    private String raca;
    private LocalDate dataNascimento;
    private Double peso; // Double (e não double) para aceitar null quando não informado
    private Tutor tutor;

    public Animal() {
    }

    // Construtor com os campos obrigatórios. O id é gerado pelo banco.
    public Animal(String nome, Especie especie, Tutor tutor) {
        setNome(nome);
        setEspecie(especie);
        setTutor(tutor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = Validador.limpar(nome);
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = Validador.limpar(raca);
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        this.tutor = tutor;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Nome: " + nome
                + " | Espécie: " + especie
                + " | Raça: " + (raca == null ? "-" : raca)
                + " | Nascimento: " + (dataNascimento == null ? "-" : dataNascimento.format(FORMATO_DATA))
                + " | Peso: " + (peso == null ? "-" : peso + " kg")
                + " | Tutor: " + (tutor == null ? "-" : tutor.getNome() + " (ID " + tutor.getId() + ")");
    }
}
