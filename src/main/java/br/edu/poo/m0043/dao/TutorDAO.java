package br.edu.poo.m0043.dao;

import br.edu.poo.m0043.config.ConexaoFactory;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.util.Validador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Acesso à tabela tutor.
public class TutorDAO implements CrudDAO<Tutor> {

    @Override
    public void inserir(Tutor tutor) {
        Validador.validarTutor(tutor);
        String sql = "INSERT INTO tutor (nome, cpf, telefone, email, cep, logradouro, bairro, cidade, uf) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // O try-with-resources fecha a conexão e o comando automaticamente.
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(comando, tutor);
            comando.executeUpdate();

            // Recupera o ID gerado pelo AUTO_INCREMENT.
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    tutor.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosException("Já existe um tutor cadastrado com esse CPF.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao cadastrar o tutor. Verifique se o MySQL está ligado.", e);
        }
    }

    @Override
    public List<Tutor> listar() {
        String sql = "SELECT * FROM tutor ORDER BY nome";
        List<Tutor> tutores = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                tutores.add(montarTutor(resultado));
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar os tutores. Verifique se o MySQL está ligado.", e);
        }
        return tutores;
    }

    @Override
    public Tutor buscarPorId(int id) {
        String sql = "SELECT * FROM tutor WHERE id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarTutor(resultado) : null;
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao buscar o tutor. Verifique se o MySQL está ligado.", e);
        }
    }

    @Override
    public boolean atualizar(Tutor tutor) {
        Validador.validarTutor(tutor);
        String sql = "UPDATE tutor SET nome = ?, cpf = ?, telefone = ?, email = ?, cep = ?, "
                + "logradouro = ?, bairro = ?, cidade = ?, uf = ? WHERE id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            preencherParametros(comando, tutor);
            comando.setInt(10, tutor.getId());
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosException("Já existe um tutor cadastrado com esse CPF.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao atualizar o tutor. Verifique se o MySQL está ligado.", e);
        }
    }

    @Override
    public boolean excluir(int id) {
        String sql = "DELETE FROM tutor WHERE id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            // A chave estrangeira (ON DELETE RESTRICT) impede a exclusão.
            throw new DadosException("Este tutor possui animais cadastrados e não pode ser excluído.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao excluir o tutor. Verifique se o MySQL está ligado.", e);
        }
    }

    // Preenche os 9 primeiros "?" do INSERT e do UPDATE, que seguem a mesma ordem.
    private void preencherParametros(PreparedStatement comando, Tutor tutor) throws SQLException {
        comando.setString(1, tutor.getNome());
        comando.setString(2, tutor.getCpf());
        comando.setString(3, tutor.getTelefone());
        comando.setString(4, tutor.getEmail());
        comando.setString(5, tutor.getCep());
        comando.setString(6, tutor.getLogradouro());
        comando.setString(7, tutor.getBairro());
        comando.setString(8, tutor.getCidade());
        comando.setString(9, tutor.getUf());
    }

    // Transforma a linha atual do resultado em um objeto Tutor.
    private Tutor montarTutor(ResultSet resultado) throws SQLException {
        Tutor tutor = new Tutor();
        tutor.setId(resultado.getInt("id"));
        tutor.setNome(resultado.getString("nome"));
        tutor.setCpf(resultado.getString("cpf"));
        tutor.setTelefone(resultado.getString("telefone"));
        tutor.setEmail(resultado.getString("email"));
        tutor.setCep(resultado.getString("cep"));
        tutor.setLogradouro(resultado.getString("logradouro"));
        tutor.setBairro(resultado.getString("bairro"));
        tutor.setCidade(resultado.getString("cidade"));
        tutor.setUf(resultado.getString("uf"));
        return tutor;
    }
}
