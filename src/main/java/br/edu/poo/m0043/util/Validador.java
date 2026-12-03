package br.edu.poo.m0043.util;

import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Consulta;
import br.edu.poo.m0043.model.Tutor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Reúne as validações do sistema. Cada método lança ValidacaoException se o dado for inválido.
public class Validador {

    private Validador() {
    }

    // Valida todos os campos do tutor antes de salvar no banco.
    public static void validarTutor(Tutor tutor) {
        validarNome(tutor.getNome());
        validarCpf(tutor.getCpf());
        validarTelefone(tutor.getTelefone());
        validarEmail(tutor.getEmail());
        validarCep(tutor.getCep());
        validarTamanho(tutor.getLogradouro(), 150, "Logradouro");
        validarTamanho(tutor.getBairro(), 100, "Bairro");
        validarTamanho(tutor.getCidade(), 100, "Cidade");
        validarUf(tutor.getUf());
    }

    // Valida todos os campos do animal antes de salvar no banco.
    public static void validarAnimal(Animal animal) {
        validarNome(animal.getNome());
        if (animal.getEspecie() == null) {
            throw new ValidacaoException("O campo Espécie é obrigatório.");
        }
        validarTamanho(animal.getRaca(), 100, "Raça");
        validarDataNascimento(animal.getDataNascimento());
        validarPeso(animal.getPeso());
        if (animal.getTutor() == null) {
            throw new ValidacaoException("O animal precisa ter um tutor.");
        }
    }

    // Valida todos os campos da consulta antes de salvar no banco.
    public static void validarConsulta(Consulta consulta) {
        if (consulta.getAnimal() == null) {
            throw new ValidacaoException("A consulta precisa ter um animal.");
        }
        validarDataHora(consulta.getDataHora());
        validarTextoObrigatorio(consulta.getMotivo(), 255, "Motivo");
        validarTamanho(consulta.getDiagnostico(), 500, "Diagnóstico");
        validarValor(consulta.getValor());
    }

    public static void validarNome(String nome) {
        validarTextoObrigatorio(nome, 100, "Nome");
    }

    public static void validarTextoObrigatorio(String valor, int maximo, String campo) {
        validarObrigatorio(valor, campo);
        validarTamanho(valor, maximo, campo);
    }

    public static void validarObrigatorio(String valor, String campo) {
        if (estaVazio(valor)) {
            throw new ValidacaoException("O campo " + campo + " é obrigatório.");
        }
    }

    public static void validarTamanho(String valor, int maximo, String campo) {
        if (valor != null && valor.length() > maximo) {
            throw new ValidacaoException("O campo " + campo + " deve ter no máximo " + maximo + " caracteres.");
        }
    }

    public static void validarCpf(String cpf) {
        validarObrigatorio(cpf, "CPF");
        String numeros = removerMascara(cpf);

        if (!numeros.matches("\\d{11}")) {
            throw new ValidacaoException("O CPF deve ter 11 dígitos.");
        }
        // CPFs com todos os dígitos iguais (ex.: 11111111111) passam no cálculo, mas não são válidos.
        boolean todosIguais = numeros.matches("(\\d)\\1{10}");
        int digito1 = calcularDigitoCpf(numeros, 9);
        int digito2 = calcularDigitoCpf(numeros, 10);

        if (todosIguais
                || digito1 != Character.getNumericValue(numeros.charAt(9))
                || digito2 != Character.getNumericValue(numeros.charAt(10))) {
            throw new ValidacaoException("CPF inválido: os dígitos verificadores não conferem.");
        }
    }

    // Multiplica os primeiros dígitos por pesos decrescentes, soma tudo e usa o resto da divisão por 11.
    private static int calcularDigitoCpf(String cpf, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            int numero = Character.getNumericValue(cpf.charAt(i));
            soma += numero * (quantidade + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static void validarTelefone(String telefone) {
        validarObrigatorio(telefone, "Telefone");
        if (!removerMascara(telefone).matches("\\d{10,11}")) {
            throw new ValidacaoException("O telefone deve ter 10 ou 11 dígitos, com o DDD.");
        }
    }

    // E-mail é opcional: só valida se foi preenchido.
    public static void validarEmail(String email) {
        if (estaVazio(email)) {
            return;
        }
        validarTamanho(email, 100, "E-mail");
        // Formato: texto@dominio.extensao
        if (!email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {
            throw new ValidacaoException("E-mail em formato inválido. Exemplo: nome@email.com");
        }
    }

    // CEP é opcional: só valida se foi preenchido.
    public static void validarCep(String cep) {
        if (!estaVazio(cep) && !removerMascara(cep).matches("\\d{8}")) {
            throw new ValidacaoException("O CEP deve ter 8 dígitos.");
        }
    }

    // UF é opcional: só valida se foi preenchida.
    public static void validarUf(String uf) {
        if (!estaVazio(uf) && !uf.matches("[A-Za-z]{2}")) {
            throw new ValidacaoException("A UF deve ter 2 letras. Exemplo: SP");
        }
    }

    // Data de nascimento é opcional: só valida se foi preenchida.
    public static void validarDataNascimento(LocalDate data) {
        if (data == null) {
            return;
        }
        if (data.isAfter(LocalDate.now())) {
            throw new ValidacaoException("A data de nascimento não pode ser futura.");
        }
        // Evita erros de digitação no ano, como 0020 em vez de 2020.
        if (data.getYear() < 1900) {
            throw new ValidacaoException("O ano de nascimento deve ser a partir de 1900.");
        }
    }

    // Peso é opcional: só valida se foi preenchido.
    public static void validarPeso(Double peso) {
        if (peso == null) {
            return;
        }
        if (peso <= 0) {
            throw new ValidacaoException("O peso deve ser maior que zero.");
        }
        // Limites da coluna DECIMAL(6,2). O "!" também barra valores que não são números (NaN).
        if (!(peso >= 0.01 && peso <= 9999.99)) {
            throw new ValidacaoException("O peso deve estar entre 0,01 e 9999,99 kg.");
        }
    }

    // A data pode ser futura, para permitir consultas agendadas.
    public static void validarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new ValidacaoException("O campo Data e hora é obrigatório.");
        }
        if (dataHora.getYear() < 1900) {
            throw new ValidacaoException("O ano da consulta deve ser a partir de 1900.");
        }
    }

    // Valor é opcional: só valida se foi preenchido. Zero é permitido (consulta gratuita).
    public static void validarValor(BigDecimal valor) {
        if (valor == null) {
            return;
        }
        if (valor.signum() < 0) {
            throw new ValidacaoException("O valor da consulta não pode ser negativo.");
        }
        if (valor.scale() > 2) {
            throw new ValidacaoException("O valor deve ter no máximo 2 casas decimais.");
        }
        // Limite da coluna DECIMAL(10,2).
        if (valor.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new ValidacaoException("O valor da consulta é alto demais.");
        }
    }

    // Remove pontos, traços, parênteses e espaços. Letras continuam, para serem barradas na validação.
    public static String removerMascara(String valor) {
        return valor == null ? null : valor.replaceAll("[.\\-()\\s]", "");
    }

    // Tira espaços das pontas e troca texto vazio por null (campo não informado).
    public static String limpar(String valor) {
        return estaVazio(valor) ? null : valor.trim();
    }

    public static boolean estaVazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
