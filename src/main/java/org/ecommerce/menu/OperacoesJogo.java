package org.ecommerce.menu;

import org.ecommerce.model.jogo.Categoria;
import org.ecommerce.model.jogo.Jogo;
import org.ecommerce.services.CategoriaService;
import org.ecommerce.services.JogoService;

import java.util.Scanner;
import java.util.Set;

public class OperacoesJogo {

    private final Scanner scanner;
    private final JogoService jogoService = new JogoService();
    private final CategoriaService categoriaService = new CategoriaService();

    public OperacoesJogo(Scanner scanner) {
        this.scanner = scanner;
    }

    public void cadastrarJogo() {
        try {
            System.out.print("Nome: ");
            String nome = scanner.nextLine();

            System.out.print("Descrição: ");
            String descricao = scanner.nextLine();

            System.out.print("Preço: ");
            double preco = Double.parseDouble(scanner.nextLine());
            if (preco <= 0) { System.out.println("Preço deve ser maior que zero."); return; }

            System.out.print("Estoque: ");
            int estoque = Integer.parseInt(scanner.nextLine());
            if (estoque <= 0) { System.out.println("Estoque deve ser maior que zero."); return; }

            Set<Categoria> categorias = categoriaService.listarTodas();
            System.out.println("\n=== Categorias ===");
            categorias.forEach(c -> System.out.println(c.getId() + " - " + c.getNome()));

            System.out.print("\nCódigo da categoria: ");
            long categoriaId = Long.parseLong(scanner.nextLine());

            Categoria categoria = categorias.stream()
                .filter(c -> c.getId().equals(categoriaId))
                .findFirst().orElse(null);

            if (categoria == null) { System.out.println("Categoria não encontrada."); return; }

            Jogo jogo = new Jogo(nome, descricao, preco, estoque);
            jogo.setCategoria(categoria);
            Jogo salvo = jogoService.salvar(jogo);
            System.out.println("Jogo cadastrado com ID: " + salvo.getId());
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido: informe um número válido.");
        }
    }
}
