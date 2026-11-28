package org.ecommerce.menu;

import org.ecommerce.dao.ItemCarrinhoDao;
import org.ecommerce.model.carrinho.ItemCarrinho;
import org.ecommerce.model.jogo.Jogo;
import org.ecommerce.services.AutenticacaoService;
import org.ecommerce.services.JogoService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class OperacoesCarrinho {

    private final Scanner scanner;
    private final ItemCarrinhoDao itemCarrinhoDao = new ItemCarrinhoDao();
    private final JogoService jogoService = new JogoService();
    private final AutenticacaoService autenticacaoService;

    public OperacoesCarrinho(Scanner scanner, AutenticacaoService autenticacaoService) {
        this.scanner = scanner;
        this.autenticacaoService = autenticacaoService;
    }

    public void adicionarJogo() {
        try {
            List<Jogo> jogos = jogoService.listarTodos();
            if (jogos.isEmpty()) { System.out.println("Nenhum jogo disponível."); return; }

            System.out.println("\n=== Jogos Disponíveis ===");
            System.out.printf("%-5s %-25s %-10s %-10s%n", "ID", "Nome", "Preço", "Estoque");
            jogos.forEach(j -> System.out.printf("%-5d %-25s R$ %-7.2f %-10d%n", j.getId(), j.getNome(), j.getPreco(), j.getEstoque()));

            Long usuarioId = autenticacaoService.retornaUsuarioLogado().getId();

            System.out.print("\nID do jogo: ");
            Long jogoId = Long.parseLong(scanner.nextLine());

            System.out.print("Quantidade: ");
            int quantidade = Integer.parseInt(scanner.nextLine());

            itemCarrinhoDao.adicionarJogo(usuarioId, jogoId, quantidade);
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido: informe um número válido.");
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void removerJogo() {
        try {
            Long usuarioId = autenticacaoService.retornaUsuarioLogado().getId();
            List<ItemCarrinho> itens = itemCarrinhoDao.listarPorUsuario(usuarioId);

            if (itens.isEmpty()) { System.out.println("Seu carrinho está vazio."); return; }

            System.out.println("\n=== Itens do Carrinho ===");
            System.out.printf("%-5s %-25s %-10s%n", "ID", "Nome", "Qtd");
            itens.forEach(i -> System.out.printf("%-5d %-25s %-10d%n", i.getJogo().getId(), i.getJogo().getNome(), i.getQuantidade()));

            System.out.print("\nID do jogo que deseja remover: ");
            Long jogoId = Long.parseLong(scanner.nextLine());

            itemCarrinhoDao.removerUmaUnidade(usuarioId, jogoId);
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido: informe um número válido.");
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
