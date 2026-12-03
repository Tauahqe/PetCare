package br.edu.poo.m0043.view;

import br.edu.poo.m0043.dao.TutorDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.service.ViaCepService;
import br.edu.poo.m0043.util.Leitor;
import br.edu.poo.m0043.util.Validador;

import java.util.List;

// Menu com o CRUD de tutores.
public class MenuTutor {

    private final Leitor leitor;
    private final TutorDAO tutorDAO = new TutorDAO();
    private final ViaCepService viaCepService = new ViaCepService();

    public MenuTutor(Leitor leitor) {
        this.leitor = leitor;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- Tutores ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Excluir");
            System.out.println("0 - Voltar");
            opcao = leitor.lerInteiro("Opção: ");

            // Um erro mostra a mensagem e volta para o menu, sem derrubar o programa.
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (ValidacaoException | DadosException e) {
                System.out.println(e.getMessage());
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        Tutor tutor = new Tutor();
        tutor.setNome(leitor.lerValidado("Nome: ", Validador::validarNome));
        tutor.setCpf(leitor.lerValidado("CPF: ", Validador::validarCpf));
        tutor.setTelefone(leitor.lerValidado("Telefone com DDD: ", Validador::validarTelefone));
        tutor.setEmail(leitor.lerValidado("E-mail (opcional): ", Validador::validarEmail));

        String cep = leitor.lerValidado("CEP (Enter para deixar sem endereço): ", Validador::validarCep);
        if (!cep.isEmpty()) {
            definirEndereco(tutor, cep);
        }

        tutorDAO.inserir(tutor);
        System.out.println("Tutor cadastrado com o ID " + tutor.getId() + ".");
    }

    private void listar() {
        List<Tutor> tutores = tutorDAO.listar();
        if (tutores.isEmpty()) {
            System.out.println("Nenhum tutor cadastrado.");
        }
        for (Tutor tutor : tutores) {
            System.out.println(tutor);
        }
    }

    private void buscar() {
        Tutor tutor = buscarPeloIdDigitado();
        if (tutor != null) {
            System.out.println(tutor);
        }
    }

    private void atualizar() {
        Tutor tutor = buscarPeloIdDigitado();
        if (tutor == null) {
            return;
        }

        System.out.println("Aperte Enter para manter o valor atual.");
        tutor.setNome(leitor.lerAlteracao("Nome", tutor.getNome(), Validador::validarNome));
        tutor.setCpf(leitor.lerAlteracao("CPF", tutor.getCpf(), Validador::validarCpf));
        tutor.setTelefone(leitor.lerAlteracao("Telefone", tutor.getTelefone(), Validador::validarTelefone));
        tutor.setEmail(leitor.lerAlteracao("E-mail", tutor.getEmail(), Validador::validarEmail));

        String cepAtual = tutor.getCep() == null ? "-" : tutor.getCep();
        String cep = leitor.lerValidado("CEP [" + cepAtual + "] (Enter mantém o endereço): ", Validador::validarCep);
        if (!cep.isEmpty()) {
            definirEndereco(tutor, cep);
        }

        if (tutorDAO.atualizar(tutor)) {
            System.out.println("Tutor atualizado.");
        } else {
            System.out.println("O tutor não existe mais.");
        }
    }

    private void excluir() {
        Tutor tutor = buscarPeloIdDigitado();
        if (tutor == null) {
            return;
        }

        System.out.println(tutor);
        if (!leitor.lerConfirmacao("Confirma a exclusão?")) {
            System.out.println("Exclusão cancelada.");
        } else if (tutorDAO.excluir(tutor.getId())) {
            System.out.println("Tutor excluído.");
        } else {
            System.out.println("O tutor não existe mais.");
        }
    }

    // Retorna null, avisando o usuário, se o ID não existir.
    private Tutor buscarPeloIdDigitado() {
        Tutor tutor = tutorDAO.buscarPorId(leitor.lerInteiro("ID do tutor: "));
        if (tutor == null) {
            System.out.println("Tutor não encontrado.");
        }
        return tutor;
    }

    // Tenta preencher o endereço pela ViaCEP. Se não der, o usuário digita.
    private void definirEndereco(Tutor tutor, String cep) {
        try {
            if (viaCepService.preencherEndereco(tutor, cep)) {
                completarEndereco(tutor);
                System.out.println("Endereço: " + tutor.getLogradouro() + ", " + tutor.getBairro()
                        + ", " + tutor.getCidade() + "/" + tutor.getUf());
                return;
            }
            System.out.println("CEP não encontrado na ViaCEP.");
        } catch (DadosException e) {
            System.out.println("Aviso: " + e.getMessage());
        }

        System.out.println("Digite o endereço manualmente:");
        tutor.setCep(cep);
        tutor.setLogradouro(lerLogradouro());
        tutor.setBairro(lerBairro());
        tutor.setCidade(leitor.lerValidado("Cidade: ", valor -> Validador.validarTextoObrigatorio(valor, 100, "Cidade")));
        tutor.setUf(leitor.lerValidado("UF: ", valor -> {
            Validador.validarObrigatorio(valor, "UF");
            Validador.validarUf(valor);
        }));
    }

    // Em cidades com CEP único, a ViaCEP não informa a rua nem o bairro.
    private void completarEndereco(Tutor tutor) {
        if (tutor.getLogradouro() == null) {
            tutor.setLogradouro(lerLogradouro());
        }
        if (tutor.getBairro() == null) {
            tutor.setBairro(lerBairro());
        }
    }

    private String lerLogradouro() {
        return leitor.lerValidado("Logradouro: ", valor -> Validador.validarTextoObrigatorio(valor, 150, "Logradouro"));
    }

    private String lerBairro() {
        return leitor.lerValidado("Bairro: ", valor -> Validador.validarTextoObrigatorio(valor, 100, "Bairro"));
    }
}
