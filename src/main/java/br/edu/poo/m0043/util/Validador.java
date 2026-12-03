package br.edu.poo.m0043.util;

import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Tutor;

// Reúne as validações do sistema. Cada método lança ValidacaoException se o dado for inválido.
public class Validador {

    private Validador() {
    }

    // Valida todos os campos do tutor antes de salvar no banco.
    public static void validarTutor(Tutor tutor) {
        validarObrigatorio(tutor.getNome(), "Nome");
        validarTamanho(tutor.getNome(), 100, "Nome");
        validarCpf(tutor.getCpf());
        validarTelefone(tutor.getTelefone());
        validarEmail(tutor.getEmail());
        validarCep(tutor.getCep());
        validarTamanho(tutor.getLogradouro(), 150, "Logradouro");
        validarTamanho(tutor.getBairro(), 100, "Bairro");
        validarTamanho(tutor.getCidade(), 100, "Cidade");
        validarUf(tutor.getUf());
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

    // Remove pontos, traços, parênteses e espaços. Letras continuam, para serem barradas na validação.
    public static String removerMascara(String valor) {
        return valor == null ? null : valor.replaceAll("[.\\-()\\s]", "");
    }

    public static boolean estaVazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
