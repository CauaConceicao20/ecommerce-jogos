package org.ecommerce.dao;

import org.ecommerce.config.ConexaoBancoDados;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDao {

    public List<String[]> jogosMaisVendidos() throws SQLException {
        return consultar("SELECT jogo, total_vendido FROM public.vw_jogos_mais_vendidos");
    }

    public List<String[]> clientesQueMaisCompraram() throws SQLException {
        return consultar("SELECT cliente, total_pedidos FROM public.vw_clientes_mais_compraram");
    }

    public List<String[]> arrecadacaoPorCategoria() throws SQLException {
        return consultar("SELECT categoria, total_arrecadado FROM public.vw_arrecadacao_categoria");
    }

    public List<String[]> pedidosPorStatus() throws SQLException {
        return consultar("SELECT status, total_pedidos FROM public.vw_pedidos_por_status ORDER BY status");
    }

    private List<String[]> consultar(String sql) throws SQLException {
        List<String[]> resultados = new ArrayList<>();

        try (Connection conn = ConexaoBancoDados.obterConexao();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {
                resultados.add(new String[]{rs.getString(1), rs.getString(2)});
            }
        }

        return resultados;
    }
}
