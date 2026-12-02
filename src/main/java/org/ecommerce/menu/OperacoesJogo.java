package org.ecommerce.menu;

import org.ecommerce.model.jogo.Categoria;
import org.ecommerce.model.jogo.Jogo;
import org.ecommerce.services.AutenticacaoService;
import org.ecommerce.services.CategoriaService;
import org.ecommerce.services.JogoService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class OperacoesJogo {

    private final Scanner scanner;
    private final AutenticacaoService autenticacaoService;
    private final JogoService jogoService = new JogoService();
    private final CategoriaService categoriaService = new CategoriaService();

    public OperacoesJogo(Scanner scanner, AutenticacaoService autenticacaoService) {
        this.scanner = scanner;
        this.autenticacaoService = autenticacaoService;
    }

    private boolean isAdmin() {
        var usuario = autenticacaoService.retornaUsuarioLogado();
        return usuario != null && usuario.getRole() != null
                && "ADMIN".equals(usuario.getRole().getNome());
    }

    public void cadastrarJogo() {
        if (!isAdmin()) { System.out.println("Acesso restrito ao administrador."); return; }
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

    public void editarJogo() {
        if (!isAdmin()) { System.out.println("Acesso restrito ao administrador."); return; }
        try {
            List<Jogo> jogos = jogoService.listarTodos();
            if (jogos.isEmpty()) { System.out.println("Nenhum jogo cadastrado."); return; }
            System.out.println("\n=== Jogos ===");
            jogos.forEach(j -> System.out.println(j.getId() + " - " + j.getNome() + " | R$ " + j.getPreco() + " | Estoque: " + j.getEstoque()));

            System.out.print("\nID do jogo: ");
            long id = Long.parseLong(scanner.nextLine());
            Jogo jogo = jogos.stream().filter(j -> j.getId().equals(id)).findFirst().orElse(null);
            if (jogo == null) { System.out.println("Jogo não encontrado."); return; }

            System.out.print("Nome (" + jogo.getNome() + "): ");
            String nome = scanner.nextLine();
            if (!nome.isBlank()) jogo.setNome(nome);

            System.out.print("Descrição: ");
            String descricao = scanner.nextLine();
            if (!descricao.isBlank()) jogo.setDescricao(descricao);

            System.out.print("Preço (" + jogo.getPreco() + "): ");
            String precoStr = scanner.nextLine();
            if (!precoStr.isBlank()) {
                double preco = Double.parseDouble(precoStr);
                if (preco <= 0) { System.out.println("Preço deve ser maior que zero."); return; }
                jogo.setPreco(preco);
            }

            System.out.print("Estoque (" + jogo.getEstoque() + "): ");
            String estoqueStr = scanner.nextLine();
            if (!estoqueStr.isBlank()) {
                int estoque = Integer.parseInt(estoqueStr);
                if (estoque <= 0) { System.out.println("Estoque deve ser maior que zero."); return; }
                jogo.setEstoque(estoque);
            }

            jogoService.atualizar(jogo);
            System.out.println("Jogo atualizado com sucesso.");
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido: informe um número válido.");
        }
    }

    public void desativarJogo() {
        if (!isAdmin()) { System.out.println("Acesso restrito ao administrador."); return; }
        try {
            List<Jogo> jogos = jogoService.listarTodos();
            if (jogos.isEmpty()) { System.out.println("Nenhum jogo cadastrado."); return; }
            System.out.println("\n=== Jogos ===");
            jogos.forEach(j -> System.out.println(j.getId() + " - " + j.getNome()));

            System.out.print("\nID do jogo para remover: ");
            long id = Long.parseLong(scanner.nextLine());
            if (jogos.stream().noneMatch(j -> j.getId().equals(id))) { System.out.println("Jogo não encontrado."); return; }

            try {
                jogoService.deletar(id);
                System.out.println("Jogo removido permanentemente.");
            } catch (SQLException e) {
                System.out.println("Jogo possui vínculos e não pode ser removido permanentemente.");
                System.out.print("Deseja desativá-lo em vez disso? (s/n): ");
                if ("s".equalsIgnoreCase(scanner.nextLine().trim())) {
                    jogoService.desativar(id);
                    System.out.println("Jogo desativado com sucesso.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido: informe um número válido.");
        }
    }
}
