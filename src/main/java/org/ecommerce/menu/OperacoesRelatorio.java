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
                    case "1" -> exibir("Jogos Mais Vendidos", new String[]{"Jogo", "Qtd. Vendida"}, relatorioDao.jogosMaisVendidos());
                    case "2" -> exibir("Clientes que Mais Compraram", new String[]{"Cliente", "Total de Pedidos"}, relatorioDao.clientesQueMaisCompraram());
                    case "3" -> exibir("Arrecadação por Categoria", new String[]{"Categoria", "Total Arrecadado"}, relatorioDao.arrecadacaoPorCategoria());
                    case "4" -> exibir("Pedidos por Status", new String[]{"Status", "Total de Pedidos"}, relatorioDao.pedidosPorStatus());
                    case "0" -> { return; }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro ao consultar relatório: " + e.getMessage());
            }
        }
    }

    private void exibir(String titulo, String[] colunas, List<String[]> resultados) {
        System.out.println("\n--- " + titulo + " ---");
        if (resultados.isEmpty()) {
            System.out.println("Nenhum resultado encontrado.");
            return;
        }
        System.out.printf("%-30s | %s%n", colunas[0], colunas[1]);
        System.out.println("-".repeat(50));
        for (String[] linha : resultados) {
            System.out.printf("%-30s | %s%n", linha[0], linha[1]);
        }
    }
}
