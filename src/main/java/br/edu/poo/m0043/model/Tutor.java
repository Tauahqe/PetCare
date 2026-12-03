package br.edu.poo.m0043.model;

import br.edu.poo.m0043.util.Validador;

// Responsável por um ou mais animais da clínica.
public class Tutor {

    private int id;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;
    private String cep;
    private String logradouro;
    private String bairro;
    private String cidade;
    private String uf;

    public Tutor() {
    }

    // Construtor com os campos obrigatórios. O id é gerado pelo banco.
    public Tutor(String nome, String cpf, String telefone) {
        setNome(nome);
        setCpf(cpf);
        setTelefone(telefone);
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
        this.nome = limpar(nome);
    }

    public String getCpf() {
        return cpf;
    }

    // CPF, telefone e CEP são guardados sem pontos e traços.
    public void setCpf(String cpf) {
        this.cpf = limpar(Validador.removerMascara(cpf));
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = limpar(Validador.removerMascara(telefone));
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = limpar(email);
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = limpar(Validador.removerMascara(cep));
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = limpar(logradouro);
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = limpar(bairro);
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = limpar(cidade);
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        String valor = limpar(uf);
        this.uf = valor == null ? null : valor.toUpperCase();
    }

    // Tira espaços das pontas e troca texto vazio por null (campo não informado).
    private String limpar(String valor) {
        return Validador.estaVazio(valor) ? null : valor.trim();
    }

    // Mostra "-" no lugar dos campos não informados.
    private String mostrar(String valor) {
        return valor == null ? "-" : valor;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Nome: " + nome
                + " | CPF: " + cpf
                + " | Telefone: " + telefone
                + " | E-mail: " + mostrar(email)
                + " | Endereço: " + mostrar(logradouro)
                + ", " + mostrar(bairro)
                + ", " + mostrar(cidade) + "/" + mostrar(uf)
                + " | CEP: " + mostrar(cep);
    }
}
