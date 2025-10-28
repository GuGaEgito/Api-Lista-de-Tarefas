package dao;

import bd.ConexaoBD;
import model.Produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // CREATE
    public Produto inserir(Produto p) {
        String sql = "INSERT INTO produtos (nome, preco, estoque, categoria_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getEstoque());

            if (p.getCategoriaId() != null) {
                stmt.setLong(4, p.getCategoriaId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getLong(1));
                }
            }

            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir produto: " + e.getMessage(), e);
        }
    }

    // READ ALL
    public List<Produto> buscarTodos() {
        String sql = "SELECT id, nome, preco, estoque, categoria_id FROM produtos ORDER BY id";
        List<Produto> lista = new ArrayList<>();

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar produtos: " + e.getMessage(), e);
        }

        return lista;
    }

    // READ ONE
    public Produto buscarPorId(Long id) {
        String sql = "SELECT id, nome, preco, estoque, categoria_id FROM produtos WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar produto por id: " + e.getMessage(), e);
        }

        return null;
    }

    // UPDATE
    public boolean atualizar(Long id, Produto p) {
        String sql = "UPDATE produtos SET nome = ?, preco = ?, estoque = ?, categoria_id = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getEstoque());

            if (p.getCategoriaId() != null) {
                stmt.setLong(4, p.getCategoriaId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }

            stmt.setLong(5, id);

            int linhas = stmt.executeUpdate();
            return linhas > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }

    // DELETE
    public boolean deletar(Long id) {
        String sql = "DELETE FROM produtos WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            int linhas = stmt.executeUpdate();
            return linhas > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar produto: " + e.getMessage(), e);
        }
    }

    // NOVO: listar todos os produtos de uma categoria específica
    public List<Produto> buscarPorCategoria(Long categoriaId) {
        String sql = "SELECT id, nome, preco, estoque, categoria_id FROM produtos WHERE categoria_id = ?";
        List<Produto> lista = new ArrayList<>();

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, categoriaId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(map(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar produtos por categoria: " + e.getMessage(), e);
        }

        return lista;
    }

    // monta um Produto a partir do ResultSet
    private Produto map(ResultSet rs) throws SQLException {
        return new Produto(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getDouble("preco"),
            rs.getInt("estoque"),
            rs.getObject("categoria_id") == null ? null : rs.getLong("categoria_id")
        );
    }
}
