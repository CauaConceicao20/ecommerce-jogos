package org.ecommerce.services;

import org.ecommerce.dao.PedidoDao;
import org.ecommerce.dao.StatusDao;
import org.ecommerce.model.pedido.ItemPedido;
import org.ecommerce.model.pedido.Pedido;
import org.ecommerce.model.pedido.Status;
import org.ecommerce.model.pedido.StatusPedido;

import java.sql.SQLException;
import java.util.List;

public class PedidoService {

    private PedidoDao pedidoDao = new PedidoDao();
    private StatusDao statusDao = new StatusDao();

    public Pedido criarPedido(Pedido pedido, List<ItemPedido> itens, List<Long> idsCarrinho) {
        Status statusPendente = statusDao.buscarPorNome(StatusPedido.PENDENTE.name());
        if (statusPendente == null) throw new IllegalStateException("Status PENDENTE não encontrado no banco.");
        pedido.setStatus(statusPendente);
        return pedidoDao.criarPedidoCompleto(pedido, itens, idsCarrinho);
    }

    public List<Pedido> listarPorUsuario(Long usuarioId) {
        return pedidoDao.listarPorUsuario(usuarioId);
    }

    public void finalizarPedido(Pedido pedido) throws SQLException {
        pedidoDao.finalizarPedido(pedido);
    }

}
