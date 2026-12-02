package org.ecommerce.dao;

import org.ecommerce.config.ConexaoBancoDados;
import org.ecommerce.model.jogo.Jogo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JogoDao {

    public List<Jogo> listarTodos() {
        String sql = "SELECT g.id, g.name, g.price, g.stock FROM public.games g WHERE g.active = TRUE ORDER BY g.name";
        Connection conn = null;
        PreparedStatement pstm = null;
        List<Jogo> jogos = new ArrayList<>();
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Jogo jogo = new Jogo(rs.getString("name"), null, rs.getDouble("price"), rs.getInt("stock"));
                jogo.setId(rs.getLong("id"));
                jogos.add(jogo);
            }
            return jogos;
        } catch (SQLException e) {
            e.printStackTrace();
            return jogos;
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public Jogo inserir(Jogo jogo) {
        String sql = "INSERT INTO public.games (name, description, price, stock, category_id) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstm = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            pstm.setString(1, jogo.getNome());
            pstm.setString(2, jogo.getDescricao());
            pstm.setDouble(3, jogo.getPreco());
            pstm.setInt(4, jogo.getEstoque());
            pstm.setObject(5, jogo.getCategoria().getId());
            pstm.execute();

            var rs = pstm.getGeneratedKeys();
            if (rs.next()) jogo.setId(rs.getLong(1));

            return jogo;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void atualizar(Jogo jogo) {
        String sql = "UPDATE public.games SET name = ?, description = ?, price = ?, stock = ?, updated_at = NOW() WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstm = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql);
            pstm.setString(1, jogo.getNome());
            pstm.setString(2, jogo.getDescricao());
            pstm.setDouble(3, jogo.getPreco());
            pstm.setInt(4, jogo.getEstoque());
            pstm.setLong(5, jogo.getId());
            pstm.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public void desativar(Long id) {
        String sql = "UPDATE public.games SET active = FALSE, updated_at = NOW() WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstm = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql);
            pstm.setLong(1, id);
            pstm.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public void deletar(Long id) throws SQLException {
        String sql = "DELETE FROM public.games WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstm = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql);
            pstm.setLong(1, id);
            pstm.executeUpdate();
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public int verificarEstoque(Long jogoId) {
        String sql = "SELECT stock FROM public.games WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstm = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            pstm = conn.prepareStatement(sql);
            pstm.setLong(1, jogoId);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) return rs.getInt("stock");
            throw new SQLException("Jogo não encontrado.");
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        } finally {
            try {
                if (pstm != null) pstm.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

}
