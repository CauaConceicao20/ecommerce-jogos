package org.ecommerce.menu;

import org.ecommerce.dao.RelatorioDao;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class OperacoesRelatorio {

    private final Scanner scanner;
    private final RelatorioDao relatorioDao = new RelatorioDao();

    public OperacoesRelatorio(Scanner scanner) {
        this.scanner = scanner;
    }

    public void menu() {
        while (true) {
            System.out.println("\n=== Relatórios ===");
            System.out.println("1. Jogos mais vendidos");
            System.out.println("2. Clientes que mais compraram");
            System.out.println("3. Total arrecadado por categoria");
            System.out.println("4. Pedidos por status");
            System.out.println("0. Voltar");
            System.out.print("Opção: ");

            String opcao = scanner.nextLine().trim();

            try {
                switch (opcao) {
                    case "1" -> exibir(relatorioDao.jogosMaisVendidos());
                    case "2" -> exibir(relatorioDao.clientesQueMaisCompraram());
                    case "3" -> exibir(relatorioDao.arrecadacaoPorCategoria());
                    case "4" -> exibir(relatorioDao.pedidosPorStatus());
                    case "0" -> { return; }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro ao consultar relatório: " + e.getMessage());
            }
        }
    }

    private void exibir(List<String> resultados) {
        if (resultados.isEmpty()) {
            System.out.println("Nenhum resultado encontrado.");
        } else {
            for (String resultado : resultados) {
                System.out.println(resultado);
            }
        }
    }
}