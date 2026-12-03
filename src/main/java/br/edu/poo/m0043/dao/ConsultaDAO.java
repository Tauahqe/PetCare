package br.edu.poo.m0043.dao;

import br.edu.poo.m0043.config.ConexaoFactory;
import br.edu.poo.m0043.exception.DadosException;
import br.edu.poo.m0043.exception.ValidacaoException;
import br.edu.poo.m0043.model.Animal;
import br.edu.poo.m0043.model.Consulta;
import br.edu.poo.m0043.util.Validador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Acesso à tabela consulta. Não implementa CrudDAO porque consultas só são registradas e listadas.
public class ConsultaDAO {

    // O JOIN traz também o nome do animal. As consultas abaixo só completam este SQL.
    private static final String SQL_SELECT = "SELECT consulta.*, animal.nome AS nome_animal "
            + "FROM consulta JOIN animal ON animal.id = consulta.animal_id ";

    private final AnimalDAO animalDAO = new AnimalDAO();

    public void registrar(Consulta consulta) {
        Validador.validarConsulta(consulta);
        verificarAnimal(consulta);
        String sql = "INSERT INTO consulta (animal_id, data_hora, motivo, diagnostico, valor) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setInt(1, consulta.getAnimal().getId());
            comando.setObject(2, consulta.getDataHora());
            comando.setString(3, consulta.getMotivo());
            comando.setString(4, consulta.getDiagnostico());
            comando.setBigDecimal(5, consulta.getValor());
            comando.executeUpdate();

            // Recupera o ID gerado pelo AUTO_INCREMENT.
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    consulta.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosException("O animal informado não existe mais.", e);
        } catch (SQLException e) {
            throw new DadosException("Erro ao registrar a consulta. Verifique se o MySQL está ligado.", e);
        }
    }

    // As mais recentes aparecem primeiro.
    public List<Consulta> listar() {
        String sql = SQL_SELECT + "ORDER BY consulta.data_hora DESC";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                consultas.add(montarConsulta(resultado));
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar as consultas. Verifique se o MySQL está ligado.", e);
        }
        return consultas;
    }

    // Lista somente as consultas de um animal.
    public List<Consulta> listarPorAnimal(int animalId) {
        String sql = SQL_SELECT + "WHERE consulta.animal_id = ? ORDER BY consulta.data_hora DESC";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, animalId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    consultas.add(montarConsulta(resultado));
                }
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar as consultas do animal. Verifique se o MySQL está ligado.", e);
        }
        return consultas;
    }

    // Confere no banco se o animal existe antes de registrar a consulta.
    private void verificarAnimal(Consulta consulta) {
        int animalId = consulta.getAnimal().getId();
        if (animalDAO.buscarPorId(animalId) == null) {
            throw new ValidacaoException("Não existe animal com o ID " + animalId + ".");
        }
    }

    // Transforma a linha atual do resultado em um objeto Consulta.
    private Consulta montarConsulta(ResultSet resultado) throws SQLException {
        // Aqui o animal só tem ID e nome. Para os demais dados, use AnimalDAO.buscarPorId.
        Animal animal = new Animal();
        animal.setId(resultado.getInt("animal_id"));
        animal.setNome(resultado.getString("nome_animal"));

        Consulta consulta = new Consulta();
        consulta.setId(resultado.getInt("id"));
        consulta.setAnimal(animal);
        consulta.setDataHora(resultado.getObject("data_hora", LocalDateTime.class));
        consulta.setMotivo(resultado.getString("motivo"));
        consulta.setDiagnostico(resultado.getString("diagnostico"));
        consulta.setValor(resultado.getBigDecimal("valor"));
        return consulta;
    }
}
