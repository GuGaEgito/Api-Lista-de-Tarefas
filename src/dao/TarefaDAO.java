package dao;

import bd.ConexaoBD;
import model.Tarefa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarefaDAO {


    // Métodos CRUD para a entidade Tarefa
    public List<Tarefa> listarTodas() {
        List<Tarefa> lista = new ArrayList<>();
        String sql = "SELECT id, descricao, concluida FROM tarefas";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Tarefa t = new Tarefa(
                    rs.getLong("id"),
                    rs.getString("descricao"),
                    rs.getBoolean("concluida")
                );
                lista.add(t);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar tarefas", e);
        }

        return lista;
    }
    // Buscar tarefa por ID
    public Tarefa buscarPorId(long id) {
        String sql = "SELECT id, descricao, concluida FROM tarefas WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Tarefa(
                        rs.getLong("id"),
                        rs.getString("descricao"),
                        rs.getBoolean("concluida")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar tarefa", e);
        }

        return null;
    }
    // Criar nova tarefa
    public Tarefa criar(Tarefa t) {
        String sql = "INSERT INTO tarefas (descricao, concluida) VALUES (?, ?)";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, t.getDescricao());
            stmt.setBoolean(2, t.isConcluida());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    long idGerado = rs.getLong(1);
                    t.setId(idGerado);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tarefa", e);
        }

        return t;
    }
    // Atualizar tarefa existente
    public boolean atualizar(long id, Tarefa t) {
        String sql = "UPDATE tarefas SET descricao = ?, concluida = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, t.getDescricao());
            stmt.setBoolean(2, t.isConcluida());
            stmt.setLong(3, id);

            int linhas = stmt.executeUpdate();
            return linhas > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar tarefa", e);
        }
    }
    // Deletar tarefa por ID
    public boolean deletar(long id) {
        String sql = "DELETE FROM tarefas WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int linhas = stmt.executeUpdate();
            return linhas > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar tarefa", e);
        }
    }
}
