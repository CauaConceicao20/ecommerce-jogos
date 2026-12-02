package org.ecommerce;

import org.ecommerce.config.InicializadorBancoDados;
import org.ecommerce.menu.OperacoesCarrinho;
import org.ecommerce.menu.OperacoesJogo;
import org.ecommerce.menu.OperacoesPedido;
import org.ecommerce.menu.OperacoesRelatorio;
import org.ecommerce.menu.OperacoesUsuario;
import org.ecommerce.services.AutenticacaoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AutenticacaoService autenticacaoService = new AutenticacaoService();
    private static final OperacoesUsuario OPERACOES_USUARIO = new OperacoesUsuario(scanner, autenticacaoService);
    private static final OperacoesJogo OPERACOES_JOGO = new OperacoesJogo(scanner, autenticacaoService);
    private static final OperacoesPedido OPERACOES_PEDIDO = new OperacoesPedido(scanner, autenticacaoService);
    private static final OperacoesCarrinho OPERACOES_CARRINHO = new OperacoesCarrinho(scanner, autenticacaoService);
    private static final OperacoesRelatorio OPERACOES_RELATORIO = new OperacoesRelatorio(scanner);

    public static void main(String[] args) {
        try {
            InicializadorBancoDados.executar();
        } catch (SQLException e) {
            System.err.println("Falha ao inicializar o banco de dados: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Falha ao carregar o script do banco: " + e.getMessage());
            System.exit(1);
        }

        int opcao = 0;
        do {
            boolean logado = autenticacaoService.retornaUsuarioLogado() != null;

            System.out.println("\n=== E-commerce de Jogos ===");

            if (!logado) {
                System.out.println("1. Login");
                System.out.println("2. Cadastrar usuário");
                System.out.println("0. Sair");
                System.out.print("Opção: ");
                String entradaDeslogado = scanner.nextLine().trim();
                if (entradaDeslogado.isEmpty()) continue;
                opcao = Integer.parseInt(entradaDeslogado);

                switch (opcao) {
                    case 1 -> OPERACOES_USUARIO.login();
                    case 2 -> OPERACOES_USUARIO.cadastrarUsuario();
                    case 0 -> System.out.println("Saindo...");
                    default -> System.out.println("Opção inválida.");
                }
            } else {
                System.out.println("1. Colocar jogo no carrinho");
                System.out.println("2. Remover jogo do carrinho");
                System.out.println("3. Fazer pedido");
                System.out.println("4. Finalizar pedido");
                System.out.println("5. Deslogar");
                if (administrador()) System.out.println("6. Cadastrar jogo");
                if (administrador()) System.out.println("7. Editar jogo");
                if (administrador()) System.out.println("8. Remover jogo");
                if (administrador()) System.out.println("9. Relatórios");
                System.out.println("0. Sair");
                System.out.print("Opção: ");
                String entradaLogado = scanner.nextLine().trim();
                if (entradaLogado.isEmpty()) continue;
                opcao = Integer.parseInt(entradaLogado);

                switch (opcao) {
                    case 1 -> OPERACOES_CARRINHO.adicionarJogo();
                    case 2 -> OPERACOES_CARRINHO.removerJogo();
                    case 3 -> OPERACOES_PEDIDO.fazerPedido();
                    case 4 -> OPERACOES_PEDIDO.finalizarPedido();
                    case 5 -> autenticacaoService.logout();
                    case 6 -> OPERACOES_JOGO.cadastrarJogo();
                    case 7 -> OPERACOES_JOGO.editarJogo();
                    case 8 -> OPERACOES_JOGO.desativarJogo();
                    case 9 -> {
                        if (administrador()) OPERACOES_RELATORIO.menu();
                        else System.out.println("Acesso restrito ao administrador.");
                    }
                    case 0 -> System.out.println("Saindo...");
                    default -> System.out.println("Opção inválida.");
                }
            }
            
        } while (opcao != 0);
    }
    private static boolean administrador() {
        var usuario = autenticacaoService.retornaUsuarioLogado();

        return usuario != null && usuario.getRole() != null
                && "ADMIN".equals(usuario.getRole().getNome());
    }
}
