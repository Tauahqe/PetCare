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
        this.nome = Validador.limpar(nome);
    }

    public String getCpf() {
        return cpf;
    }

    // CPF, telefone e CEP são guardados sem pontos e traços.
    public void setCpf(String cpf) {
        this.cpf = Validador.limpar(Validador.removerMascara(cpf));
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = Validador.limpar(Validador.removerMascara(telefone));
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validador.limpar(email);
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = Validador.limpar(Validador.removerMascara(cep));
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = Validador.limpar(logradouro);
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = Validador.limpar(bairro);
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = Validador.limpar(cidade);
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        String valor = Validador.limpar(uf);
        this.uf = valor == null ? null : valor.toUpperCase();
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
