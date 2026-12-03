package br.edu.poo.m0043.dao;

import br.edu.poo.m0043.config.ConexaoFactory;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Especie;
import br.edu.poo.m0043.model.Tutor;
import br.edu.poo.m0043.util.Validador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Acesso à tabela animal.
public class AnimalDAO implements CrudDAO<Animal> {

    // O JOIN traz também o nome do tutor. As consultas abaixo só completam este SQL.
    private static final String SQL_SELECT = "SELECT animal.*, tutor.nome AS nome_tutor "
            + "FROM animal JOIN tutor ON tutor.id = animal.tutor_id ";

    private final TutorDAO tutorDAO = new TutorDAO();

    @Override
    public void inserir(Animal animal) {
        Validador.validarAnimal(animal);
        verificarTutor(animal);
        String sql = "INSERT INTO animal (nome, especie, raca, data_nascimento, peso, tutor_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(comando, animal);
            comando.executeUpdate();

            // Recupera o ID gerado pelo AUTO_INCREMENT.
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    animal.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosException("O tutor informado não existe mais.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao cadastrar o animal. Verifique se o MySQL está ligado.", e);
        }
    }

    @Override
    public List<Animal> listar() {
        String sql = SQL_SELECT + "ORDER BY animal.nome";
        List<Animal> animais = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                animais.add(montarAnimal(resultado));
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar os animais. Verifique se o MySQL está ligado.", e);
        }
        return animais;
    }

    // Lista somente os animais de um tutor.
    public List<Animal> listarPorTutor(int tutorId) {
        String sql = SQL_SELECT + "WHERE animal.tutor_id = ? ORDER BY animal.nome";
        List<Animal> animais = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, tutorId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    animais.add(montarAnimal(resultado));
                }
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar os animais do tutor. Verifique se o MySQL está ligado.", e);
        }
        return animais;
    }

    @Override
    public Animal buscarPorId(int id) {
        String sql = SQL_SELECT + "WHERE animal.id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarAnimal(resultado) : null;
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao buscar o animal. Verifique se o MySQL está ligado.", e);
        }
    }

    @Override
    public boolean atualizar(Animal animal) {
        Validador.validarAnimal(animal);
        verificarTutor(animal);
        String sql = "UPDATE animal SET nome = ?, especie = ?, raca = ?, data_nascimento = ?, "
                + "peso = ?, tutor_id = ? WHERE id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            preencherParametros(comando, animal);
            comando.setInt(7, animal.getId());
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosException("O tutor informado não existe mais.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao atualizar o animal. Verifique se o MySQL está ligado.", e);
        }
    }

    // As consultas do animal são excluídas junto (ON DELETE CASCADE).
    @Override
    public boolean excluir(int id) {
        String sql = "DELETE FROM animal WHERE id = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DadosException("Erro ao excluir o animal. Verifique se o MySQL está ligado.", e);
        }
    }

    // Confere no banco se o tutor existe antes de salvar o animal.
    private void verificarTutor(Animal animal) {
        int tutorId = animal.getTutor().getId();
        if (tutorDAO.buscarPorId(tutorId) == null) {
            throw new ValidacaoException("Não existe tutor com o ID " + tutorId + ".");
        }
    }

    // Preenche os 6 primeiros "?" do INSERT e do UPDATE, que seguem a mesma ordem.
    private void preencherParametros(PreparedStatement comando, Animal animal) throws SQLException {
        comando.setString(1, animal.getNome());
        comando.setString(2, animal.getEspecie().name());
        comando.setString(3, animal.getRaca());
        // setObject aceita null, para os campos opcionais.
        comando.setObject(4, animal.getDataNascimento());
        comando.setObject(5, animal.getPeso());
        comando.setInt(6, animal.getTutor().getId());
    }

    // Transforma a linha atual do resultado em um objeto Animal.
    private Animal montarAnimal(ResultSet resultado) throws SQLException {
        // Aqui o tutor só tem ID e nome. Para os demais dados, use TutorDAO.buscarPorId.
        Tutor tutor = new Tutor();
        tutor.setId(resultado.getInt("tutor_id"));
        tutor.setNome(resultado.getString("nome_tutor"));

        Animal animal = new Animal();
        animal.setId(resultado.getInt("id"));
        animal.setNome(resultado.getString("nome"));
        animal.setEspecie(Especie.valueOf(resultado.getString("especie")));
        animal.setRaca(resultado.getString("raca"));
        animal.setDataNascimento(resultado.getObject("data_nascimento", LocalDate.class));
        animal.setPeso(resultado.getObject("peso", Double.class));
        animal.setTutor(tutor);
        return animal;
    }
}
