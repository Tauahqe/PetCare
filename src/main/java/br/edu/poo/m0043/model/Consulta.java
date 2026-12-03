package br.edu.poo.m0043.model;

import br.edu.poo.m0043.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Atendimento de um animal na clínica.
public class Consulta {

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private Animal animal;
    private LocalDateTime dataHora;
    private String motivo;
    private String diagnostico;
    private BigDecimal valor; // BigDecimal é mais preciso que double para dinheiro

    public Consulta() {
    }

    // Construtor com os campos obrigatórios. O id é gerado pelo banco.
    public Consulta(Animal animal, LocalDateTime dataHora, String motivo) {
        setAnimal(animal);
        setDataHora(dataHora);
        setMotivo(motivo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = Validador.limpar(motivo);
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = Validador.limpar(diagnostico);
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    // Formata no padrão brasileiro, com vírgula: R$ 150,00
    private String mostrarValor() {
        return valor == null ? "-" : String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", valor);
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Data: " + (dataHora == null ? "-" : dataHora.format(FORMATO_DATA_HORA))
                + " | Animal: " + (animal == null ? "-" : animal.getNome() + " (ID " + animal.getId() + ")")
                + " | Motivo: " + motivo
                + " | Diagnóstico: " + (diagnostico == null ? "-" : diagnostico)
                + " | Valor: " + mostrarValor();
    }
}
