import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class projeto {

    // -----------------------------
    // Constantes
    // -----------------------------
    final static int MAX_PRODUTOS = 100;
    final static int MAX_ITENS_VENDA = 50;
    final static int MAX_HIST_PEDIDOS = 200;
    final static int MAX_HIST_ITENS = 1000;
    final static int LIMIAR_ESTOQUE_BAIXO = 10;

    // -----------------------------
    // Catálogo de produtos
    // -----------------------------
    static int[] idsProdutos = new int[MAX_PRODUTOS];
    static String[] nomesProdutos = new String[MAX_PRODUTOS];
    static double[] precosProdutos = new double[MAX_PRODUTOS];
    static int[] estoquesProdutos = new int[MAX_PRODUTOS];
    static int produtosCount = 0;

    // -----------------------------
    // Venda atual
    // -----------------------------
    static int[] vendaAtualIds = new int[MAX_ITENS_VENDA];
    static int[] vendaAtualQuantidades = new int[MAX_ITENS_VENDA];
    static int vendaAtualCount = 0;

    // -----------------------------
    // Histórico de pedidos
    // -----------------------------
    static int[] historicoIdsPedidos = new int[MAX_HIST_PEDIDOS];
    static double[] historicoValoresPedidos = new double[MAX_HIST_PEDIDOS];
    static int historicoPedidosCount = 0;

    static int[][] historicoItensVendidos = new int[MAX_HIST_ITENS][3];
    // cada linha: [pedidoId, produtoId, quantidade]
    static int historicoItensCount = 0;

    // -----------------------------
    // Controle
    // -----------------------------
    static boolean baseInicializada = false;
    static int nextPedidoId = 1001;

    // -----------------------------
    // Funções
    // -----------------------------

    // Inicializa a base de produtos
    static void inicializarBase() {
        idsProdutos[0] = 1;
        nomesProdutos[0] = "Mouse";
        precosProdutos[0] = 50.00;
        estoquesProdutos[0] = 20;


        idsProdutos[1] = 2;
        nomesProdutos[1] = "Teclado";
        precosProdutos[1] = 100.00;
        estoquesProdutos[1] = 20;


        idsProdutos[2] = 3;
        nomesProdutos[2] = "Monitor";
        precosProdutos[2] = 600.00;
        estoquesProdutos[2] = 10;


        idsProdutos[3] = 4;
        nomesProdutos[3] = "Tv";
        precosProdutos[3] = 3000.00;
        estoquesProdutos[3] = 5;


        idsProdutos[4] = 5;
        nomesProdutos[4] = "Notebook";
        precosProdutos[4] = 4000.00;
        estoquesProdutos[4] = 3;


        produtosCount = 5;
        baseInicializada = true;
        System.out.println("Base de produtos inicializada com sucesso!");
    }

    // Exibe o catálogo de produtos com estoque > 0
    static void exibirCatalogo() {
        if (!baseInicializada || produtosCount == 0) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        System.out.println("\n--- Catálogo de Produtos ---");
        System.out.printf("%-5s %-20s %-10s %-10s%n", "ID", "Nome", "Preço", "Estoque");
        for (int i = 0; i < produtosCount; i++) {
            if (estoquesProdutos[i] > 0) {
                System.out.printf("%-5d %-20s %-10.2f %-10d%n",
                        idsProdutos[i], nomesProdutos[i], precosProdutos[i], estoquesProdutos[i]);
            }
        }
    }

    // Busca o índice de um produto pelo ID
    static int buscarProdutoPorId(int id) {
        for (int i = 0; i < produtosCount; i++) {
            if (idsProdutos[i] == id) return i;
        }
        return -1;
    }

    // Adiciona produto à venda
    static void adicionarProdutoVenda(Scanner sc) {
        if (!baseInicializada) { System.out.println("Erro: base de produtos não inicializada."); return; }

        System.out.print("Digite o ID do produto: ");
        int id = sc.nextInt();
        int idx = buscarProdutoPorId(id);

        if (idx == -1) { System.out.println("Produto não encontrado."); return; }

        System.out.print("Digite a quantidade: ");
        int qtd = sc.nextInt();

        if (qtd <= 0) { System.out.println("Quantidade inválida."); return; }

        if (qtd > estoquesProdutos[idx]) {
            System.out.println("Estoque insuficiente. Disponível: " + estoquesProdutos[idx]);
            return;
        }

        if (vendaAtualCount >= MAX_ITENS_VENDA) { System.out.println("Venda atual cheia!"); return; }

        vendaAtualIds[vendaAtualCount] = id;
        vendaAtualQuantidades[vendaAtualCount] = qtd;
        vendaAtualCount++;
        System.out.println("Produto adicionado à venda com sucesso!");
    }

    // Mostra o resumo da venda atual
    static void exibirResumoVenda() {
        if (vendaAtualCount == 0) {
            System.out.println("Nenhum produto na venda atual.");
            return;
        }

        double total = 0;
        System.out.println("\n--- Resumo da Venda Atual ---");
        System.out.printf("%-3s %-5s %-20s %-5s %-10s %-10s%n", "#", "ID", "Descrição", "QTD", "Vl. Unit.", "Vl. Total");

        for (int i = 0; i < vendaAtualCount; i++) {
            int id = vendaAtualIds[i];
            int idx = buscarProdutoPorId(id);
            int qtd = vendaAtualQuantidades[i];
            double subtotal = qtd * precosProdutos[idx];
            total += subtotal;

            System.out.printf("%-3d %-5d %-20s %-5d %-10.2f %-10.2f%n", i+1, id, nomesProdutos[idx], qtd, precosProdutos[idx], subtotal);
        }
        System.out.printf("TOTAL: R$ %.2f%n", total);
    }

    // Finaliza venda e gera nota fiscal
    static void finalizarVenda() {
        if (vendaAtualCount == 0) { System.out.println("Nenhum produto na venda atual."); return; }

        double total = 0;

        // Atualiza estoque e histórico
        for (int i = 0; i < vendaAtualCount; i++) {
            int id = vendaAtualIds[i];
            int idx = buscarProdutoPorId(id);
            int qtd = vendaAtualQuantidades[i];
            estoquesProdutos[idx] -= qtd;
            total += precosProdutos[idx] * qtd;

            if (historicoItensCount < MAX_HIST_ITENS) {
                historicoItensVendidos[historicoItensCount][0] = nextPedidoId;
                historicoItensVendidos[historicoItensCount][1] = id;
                historicoItensVendidos[historicoItensCount][2] = qtd;
                historicoItensCount++;
            }
        }

        if (historicoPedidosCount < MAX_HIST_PEDIDOS) {
            historicoIdsPedidos[historicoPedidosCount] = nextPedidoId;
            historicoValoresPedidos[historicoPedidosCount] = total;
            historicoPedidosCount++;
        }

        imprimirNotaFiscal(nextPedidoId);
        vendaAtualCount = 0;
        nextPedidoId++;
    }

    // Imprime nota fiscal formatada
    static void imprimirNotaFiscal(int pedidoId) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String data = now.format(formatter);

        System.out.println("*********************************************************************************************");
        System.out.println("* MACKSHOP *");
        System.out.println("* CNPJ: 12.345.678/0001-99 *");
        System.out.println("*********************************************************************************************");
        System.out.println("* NOTA FISCAL - VENDA AO CONSUMIDOR *");
        System.out.println("* Pedido ID: " + pedidoId + " *");
        System.out.println("* Data de Emissão: " + data + " *");
        System.out.println("*********************************************************************************************");
        System.out.printf("%-3s %-5s %-20s %-5s %-10s %-10s%n", "#", "ID", "DESCRIÇÃO", "QTD", "VL. UNIT.", "VL. TOTAL");
        System.out.println("-----------------------------------------------------------------------------------------------------------");

        double total = 0;
        int itemNum = 1;
        for (int i = 0; i < historicoItensCount; i++) {
            if (historicoItensVendidos[i][0] == pedidoId) {
                int id = historicoItensVendidos[i][1];
                int qtd = historicoItensVendidos[i][2];
                int idx = buscarProdutoPorId(id);
                double subtotal = qtd * precosProdutos[idx];
                total += subtotal;
                System.out.printf("%-3d %-5d %-20s %-5d %-10.2f %-10.2f%n",
                        itemNum, id, nomesProdutos[idx], qtd, precosProdutos[idx], subtotal);
                itemNum++;
            }
        }

        System.out.println("-----------------------------------------------------------------------------------------------------------");
        System.out.printf("SUBTOTAL: R$ %.2f%n", total);
        System.out.printf("TOTAL: R$ %.2f%n", total);
        System.out.println("*********************************************************************************************");
        System.out.println("* OBRIGADO PELA PREFERÊNCIA! VOLTE SEMPRE! *");
        System.out.println("*********************************************************************************************");
    }

    // Exibe histórico de todas as vendas-
    static void exibirHistorico() {
        if (historicoPedidosCount == 0) { System.out.println("Nenhum pedido registrado."); return; }
        System.out.println("\n--- Histórico de Pedidos ---");
        System.out.printf("%-10s %-10s%n", "ID Pedido", "Valor Total");
        for (int i = 0; i < historicoPedidosCount; i++) {
            System.out.printf("%-10d %-10.2f%n", historicoIdsPedidos[i], historicoValoresPedidos[i]);
        }
    }

    // Busca venda específica pelo ID
    static void buscarVenda(Scanner sc) {
        System.out.print("Digite o ID do pedido: ");
        int pedidoId = sc.nextInt();
        boolean encontrado = false;
        for (int i = 0; i < historicoPedidosCount; i++) {
            if (historicoIdsPedidos[i] == pedidoId) {
                encontrado = true;
                break;
            }
        }
        if (!encontrado) { System.out.println("Pedido não encontrado."); return; }
        imprimirNotaFiscal(pedidoId);
    }

    // Repor estoque
    static void reporEstoque(Scanner sc) {
        System.out.print("Digite o ID do produto: ");
        int id = sc.nextInt();
        int idx = buscarProdutoPorId(id);
        if (idx == -1) { System.out.println("Produto não encontrado."); return; }
        System.out.print("Digite a quantidade a adicionar: ");
        int qtd = sc.nextInt();
        if (qtd <= 0) { System.out.println("Quantidade inválida."); return; }
        estoquesProdutos[idx] += qtd;
        System.out.println("Estoque atualizado com sucesso!");
    }

    // Relatório de estoque baixo
    static void relatorioEstoqueBaixo() {
        System.out.println("\n--- Produtos com Estoque Baixo ---");
        System.out.printf("%-5s %-20s %-10s%n", "ID", "Nome", "Estoque");
        boolean algum = false;
        for (int i = 0; i < produtosCount; i++) {
            if (estoquesProdutos[i] < LIMIAR_ESTOQUE_BAIXO) {
                System.out.printf("%-5d %-20s %-10d%n", idsProdutos[i], nomesProdutos[i], estoquesProdutos[i]);
                algum = true;
            }
        }
        if (!algum) System.out.println("Nenhum produto com estoque baixo.");
    }

    // -----------------------------
    // Main - Menu
    // -----------------------------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcao = 0;

        while (opcao != 9) {
            System.out.println("\n===== MACKSHOP =====");
            System.out.println("1 - Inicializar Base de Produtos");
            System.out.println("2 - Exibir Catálogo");
            System.out.println("3 - Adicionar Item à Venda");
            System.out.println("4 - Ver Resumo da Venda Atual");
            System.out.println("5 - Finalizar Venda");
            System.out.println("6 - Ver Histórico de Vendas");
            System.out.println("7 - Buscar Venda Específica");
            System.out.println("8 - Repor Estoque (Admin)");
            System.out.println("9 - Relatório de Estoque Baixo (Admin) / Sair");
            System.out.print("Escolha uma opção: ");
            opcao = sc.nextInt();

            switch (opcao) {
                case 1: inicializarBase(); break;
                case 2: exibirCatalogo(); break;
                case 3: adicionarProdutoVenda(sc); break;
                case 4: exibirResumoVenda(); break;
                case 5: finalizarVenda(); break;
                case 6: exibirHistorico(); break;
                case 7: buscarVenda(sc); break;
                case 8: reporEstoque(sc); break;
                case 9: relatorioEstoqueBaixo(); System.out.println("Saindo..."); break;
                default: System.out.println("Opção inválida!");
            }
        }

        sc.close();
    }
}
