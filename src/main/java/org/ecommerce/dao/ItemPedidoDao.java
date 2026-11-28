package org.ecommerce.dao;

import org.ecommerce.model.pedido.ItemPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ItemPedidoDao {

    public void inserir(List<ItemPedido> itens, Connection conn) throws SQLException {
        String sql = "INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            for (ItemPedido item : itens) {
                pstm.setInt(1, item.getQuantidade());
                pstm.setDouble(2, item.getPreco());
                pstm.setLong(3, item.getPedido().getId());
                pstm.setLong(4, item.getJogo().getId());
                pstm.addBatch();
            }
            pstm.executeBatch();
        }
    }
}
