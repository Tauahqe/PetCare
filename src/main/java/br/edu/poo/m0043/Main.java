package br.edu.poo.m0043;

import br.edu.poo.m0043.dao.TutorDAO;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.service.ViaCepService;

public class Main {

    private static final ViaCepService viaCepService = new ViaCepService();

    // Fase 4: demonstração da ViaCEP no cadastro e na atualização. Será trocada pelo menu na Fase 5.
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();

        try {
            // Cadastro: o endereço vem da API (dados pessoais fictícios)
            Tutor tutor = new Tutor("Maria Exemplo", "529.982.247-25", "(11) 98888-7777");
            definirEndereco(tutor, "01001-000");
            tutorDAO.inserir(tutor);
            System.out.println("Cadastrado: " + tutorDAO.buscarPorId(tutor.getId()));

            // Atualização: um novo CEP troca o endereço
            definirEndereco(tutor, "20040-020");
            tutorDAO.atualizar(tutor);
            System.out.println("Atualizado: " + tutorDAO.buscarPorId(tutor.getId()));

            // CEP que não existe: avisa e mantém o endereço atual
            definirEndereco(tutor, "99999-999");

            System.out.println("Excluído: " + tutorDAO.excluir(tutor.getId()));
        } catch (ValidacaoException e) {
            System.out.println("Dado inválido: " + e.getMessage());
        } catch (DadosException e) {
            System.out.println("Erro no banco: " + e.getMessage());
        }
    }

    // Se a ViaCEP falhar, só avisa: o cadastro do tutor continua.
    private static void definirEndereco(Tutor tutor, String cep) {
        try {
            if (viaCepService.preencherEndereco(tutor, cep)) {
                System.out.println("Endereço encontrado para o CEP " + cep + ".");
            } else {
                System.out.println("CEP " + cep + " não encontrado.");
            }
        } catch (DadosException e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }
}
