package org.ecommerce.dao;

import org.ecommerce.config.ConexaoBancoDados;
import org.ecommerce.model.pedido.ItemPedido;
import org.ecommerce.model.pedido.Pedido;
import org.ecommerce.model.pedido.Status;
import org.ecommerce.model.pedido.StatusPedido;
import org.ecommerce.model.usuario.Usuario;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDao {

    private ItemPedidoDao itemPedidoDao = new ItemPedidoDao();

    private ItemCarrinhoDao itemCarrinhoDao = new ItemCarrinhoDao();

    public Pedido criarPedidoCompleto(Pedido pedido, List<ItemPedido> itemPedidos, List<Long> idsCarrinho) {
        Connection conn = null;
        try {
            conn = ConexaoBancoDados.obterConexao();
            conn.setAutoCommit(false);

            inserir(pedido, conn);

            itemPedidoDao.inserir(itemPedidos, conn);

            itemCarrinhoDao.removerItens(idsCarrinho, conn);

            conn.commit();
            return pedido;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return null;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public Pedido inserir(Pedido pedido, Connection conn) throws SQLException {
        String sql = "INSERT INTO public.orders (quantity, total, user_id, status_id) VALUES (?, ?, ?, ?)";

        PreparedStatement pstm = null;
        try {
            pstm = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstm.setInt(1, pedido.getQuantidade());
            pstm.setDouble(2, pedido.getTotal());
            pstm.setLong(3, pedido.getUsuario().getId());
            pstm.setLong(4, pedido.getStatus().getId());
            pstm.execute();

            ResultSet rs = pstm.getGeneratedKeys();
            if (rs.next()) pedido.setId(rs.getLong(1));

            return pedido;
        } finally {
            if (pstm != null) pstm.close();
        }
    }

    public List<Pedido> listarPorUsuario(Long usuarioId) {
        String sql = """
                SELECT o.id, o.quantity, o.total, s.name AS status_name
                FROM public.orders o
                JOIN public.status s ON s.id = o.status_id
                WHERE o.user_id = ?
                ORDER BY o.id
                """;
        try (Connection conn = ConexaoBancoDados.obterConexao();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setLong(1, usuarioId);
            ResultSet rs = pstm.executeQuery();
            List<Pedido> pedidos = new ArrayList<>();
            while (rs.next()) {
                Pedido p = new Pedido();
                p.setId(rs.getLong("id"));
                p.setQuantidade(rs.getInt("quantity"));
                p.setTotal(rs.getDouble("total"));
                Status status = new Status();
                status.setName(StatusPedido.valueOf(rs.getString("status_name")));
                p.setStatus(status);
                Usuario u = new Usuario();
                u.setId(usuarioId);
                p.setUsuario(u);
                pedidos.add(p);
            }
            return pedidos;
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void finalizarPedido(Pedido pedido) throws SQLException {
        String sql = "CALL public.finalizar_pedido(?)";
        try (Connection conn = ConexaoBancoDados.obterConexao();
             CallableStatement cstm = conn.prepareCall(sql)) {
            cstm.setLong(1, pedido.getId());
            cstm.execute();
        }
    }
}
