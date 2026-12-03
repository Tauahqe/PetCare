package br.edu.poo.m0043.service;

import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.util.Validador;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Consulta a API pública ViaCEP para descobrir o endereço a partir do CEP.
public class ViaCepService {

    private static final String URL_BASE = "https://viacep.com.br/ws/";

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final Gson gson = new Gson();

    // Preenche CEP, logradouro, bairro, cidade e UF do tutor.
    // Retorna false, sem alterar o tutor, se o CEP não existir.
    // Lança DadosException se a API falhar (sem internet, por exemplo).
    public boolean preencherEndereco(Tutor tutor, String cep) {
        Validador.validarObrigatorio(cep, "CEP");
        Validador.validarCep(cep);

        RespostaViaCep resposta = consultar(Validador.removerMascara(cep));
        if (resposta.erro) {
            return false;
        }

        tutor.setCep(cep);
        // Em cidades com CEP único, a API devolve logradouro e bairro vazios.
        tutor.setLogradouro(resposta.logradouro);
        tutor.setBairro(resposta.bairro);
        tutor.setCidade(resposta.localidade);
        tutor.setUf(resposta.uf);
        return true;
    }

    // Faz a requisição HTTP e converte o JSON recebido em objeto.
    private RespostaViaCep consultar(String cep) {
        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + cep + "/json/"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                throw new DadosException("A ViaCEP não respondeu corretamente (código " + resposta.statusCode() + ").");
            }

            RespostaViaCep dados = gson.fromJson(resposta.body(), RespostaViaCep.class);
            if (dados == null) {
                throw new DadosException("A ViaCEP devolveu uma resposta vazia.");
            }
            return dados;
        } catch (IOException e) {
            throw new DadosException("Não foi possível acessar a ViaCEP. Verifique sua internet.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DadosException("A consulta à ViaCEP foi interrompida.", e);
        } catch (JsonParseException e) {
            throw new DadosException("A ViaCEP devolveu uma resposta inválida.", e);
        }
    }

    // Os nomes dos atributos são iguais aos do JSON, para o Gson preencher sozinho.
    private static class RespostaViaCep {
        private String logradouro;
        private String bairro;
        private String localidade; // a ViaCEP chama a cidade de "localidade"
        private String uf;
        private boolean erro; // só vem no JSON quando o CEP não existe
    }
}
