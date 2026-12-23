package com.ordermanagermvc.view;

import java.util.NoSuchElementException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.ordermanagermvc.controller.BonecoController;
import com.ordermanagermvc.controller.PedidoController;
import com.ordermanagermvc.controller.ClienteController;
import com.ordermanagermvc.model.entity.Boneco;
import com.ordermanagermvc.model.entity.Pagamento;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.entity.Cliente;
import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPedido;
import com.ordermanagermvc.controller.EnderecoController;
import com.ordermanagermvc.model.entity.Endereco;
import com.ordermanagermvc.util.Logger;


public class ConsoleView {



    private final PedidoController pedidoController;
    private final ClienteController clienteController;
    private final EnderecoController enderecoController;
    private final BonecoController bonecoController;
    private final Scanner scanner;


    public ConsoleView(PedidoController pedidoController, ClienteController clienteController, EnderecoController enderecoController, BonecoController bonecoController) {
        this.pedidoController = pedidoController;
        this.clienteController = clienteController;
        this.enderecoController = enderecoController;
        this.bonecoController = bonecoController;
        this.scanner = new Scanner(System.in);
    }





    public void exibirMenu() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== GERENCIADOR DE PEDIDOS ===");
            System.out.println("1. Cadastrar Cliente");
            System.out.println("2. Listar Clientes");
            System.out.println("3. Incluir Novo Pedido");
            System.out.println("4. Listar Todos os Pedidos");
            System.out.println("5: Listar Pedidos de um Cliente");
            System.out.println("6: Incluir Endereço a um cliente");
            System.out.println("7: Pesquisar enderecos de um cliente");
            System.out.println("8: Consultar todos os enderecos salvos");
            System.out.println("9: Exportar relatorio de Pedidos em CSV");
            System.out.println("10: Criar Estoque de Bonecos");
            System.out.println("11: Exibir Bonecos no Estoque");
            System.out.println("12: Cadastrar Quantidade no Estoque");
            System.out.println("13: [Simulação] Processar Pedidos em Paralelo (Threads)");
            System.out.println("14: Cancelar Pedido");
            System.out.println("15: Pesquisar Pedido por ID");
            System.out.println("16: Avancar Status do Pedido");
            System.out.println("17: Registrar Pagamento");
            System.out.println("18: Atualizar Status do Pagamento");
            System.out.println("19: Consultar Pagamentos do Pedido");
            System.out.println("20: Listar Pedidos por Status");
            System.out.println("21: Consultar Bonecos com Estoque Baixo");
            System.out.println("22: Consultar Estoque de Boneco por ID");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1 -> menuCadastrarCliente();
                    case 2 -> menuListarClientes();
                    case 3 -> menuIncluir();
                    case 4 -> menuListar();
                    case 5 -> menuListarPedidosPorCliente();
                    case 6 -> menuIncluirEndereco();
                    case 7 -> menuPesquisarEnderecosPorCliente();
                    case 8 -> menuConsultarTodosEnderecos();
                    case 9 -> menuExportarPedidos();
                    case 10 -> menuCriarBonecos();
                    case 11 -> menuExibirBoneco();
                    case 12 -> menuAdicionarEstoque();
                    case 13 -> menuProcessamentoParalelo();
                    case 14 -> menuCancelarPedido();
                    case 15 -> menuPesquisarPedido();
                    case 16 -> menuAvancarStatusPedido();
                    case 17 -> menuRegistrarPagamento();
                    case 18 -> menuAtualizarStatusPagamento();
                    case 19 -> menuConsultarPagamentos();
                    case 20 -> menuListarPedidosPorStatus();
                    case 21 -> menuConsultarEstoqueBaixo();
                    case 22 -> menuConsultarEstoqueBoneco();
                    case 0 -> System.out.println("Saindo do sistema... Até logo!");
                    default -> System.out.println("Opção inválida! Tente novamente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, digite um número válido.");
            } catch (NoSuchElementException e){
                System.out.println("Erro: Parada inesperada da entrada de dados");
                opcao = 0;
            }
        }
    }


    private void menuCadastrarCliente() {
        System.out.println("\n--- NOVO CLIENTE ---");

        String cpf = lerEntradaValidaString("Cpf");

        String nome = lerEntradaValidaString("Nome");


        String telefone = lerEntradaValidaString("Telefone");


        String email = lerEntradaValidaString("Email");

        String resposta = clienteController.cadastrar(cpf, nome, telefone, email);
        System.out.println(resposta);
    }


    private void menuListarClientes() {
        System.out.println("\n--- LISTAGEM DE CLIENTES ---");
        List<Cliente> clientes = clienteController.listar();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado até o momento.");
        } else {
            clientes.forEach(System.out::println);
        }
    }


    private void menuIncluir() {
        System.out.println("\n--- NOVO PEDIDO ---");

        String cpfCliente = lerEntradaValidaString("Cpf do Cliente");

        menuExibirBoneco();

        String bonecoId = lerEntradaValidaString("Digite o ID do Boneco escolhido");

        int quantidade = lerEntradaValidaNum("Quantidade desejada");

        String resposta = pedidoController.cadastrar(quantidade, cpfCliente, bonecoId);
        System.out.println(resposta);

    }


    private void menuListar() {
        System.out.println("\n--- LISTAGEM DE PEDIDOS ---");
        List<Pedido> pedidos = pedidoController.listar();
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado até o momento.");
        } else {
            pedidos.forEach(System.out::println);
        }
    }

    private void menuListarPedidosPorStatus() {
        System.out.println("\n--- CONSULTAR PEDIDOS POR STATUS ---");
        StatusPedido[] statusDisponiveis = StatusPedido.values();
        for (int i = 0; i < statusDisponiveis.length; i++) {
            System.out.println((i + 1) + ": " + statusDisponiveis[i]);
        }

        int opcao = lerEntradaValidaNum("Status do pedido");
        if (opcao < 1 || opcao > statusDisponiveis.length) {
            System.out.println("Status inválido.");
            return;
        }

        List<Pedido> pedidos = pedidoController.listarPorStatus(statusDisponiveis[opcao - 1]);
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido encontrado com este status.");
        } else {
            pedidos.forEach(System.out::println);
        }
    }

    private void menuConsultarEstoqueBaixo() {
        System.out.println("\n--- BONECOS COM ESTOQUE BAIXO ---");
        int limite = lerEntradaValidaNum("Limite de estoque");
        if (limite < 0) {
            System.out.println("O limite de estoque não pode ser negativo.");
            return;
        }

        List<Boneco> bonecosComEstoqueBaixo = bonecoController.listarTodos().stream()
                .filter(boneco -> boneco.getQuantidadeEstoque() <= limite)
                .toList();
        if (bonecosComEstoqueBaixo.isEmpty()) {
            System.out.println("Nenhum boneco encontrado abaixo ou no limite informado.");
        } else {
            bonecosComEstoqueBaixo.forEach(System.out::println);
        }
    }

    private void menuConsultarEstoqueBoneco() {
        System.out.println("\n--- CONSULTAR ESTOQUE DO BONECO ---");
        String bonecoId = lerEntradaValidaString("ID do Boneco");
        bonecoController.quantidadeEstoque(bonecoId)
                .ifPresentOrElse(
                        quantidade -> System.out.println("Estoque disponível: " + quantidade),
                        () -> System.out.println("Nenhum boneco encontrado com o ID " + bonecoId + "."));
    }

    private void menuListarPedidosPorCliente() {
        System.out.println("\n--- CONSULTAR PEDIDOS POR CLIENTE ---");


        String cpf = lerEntradaValidaString("Digite o CPF do CLiente").replaceAll("\\D", "");

        Optional<Cliente> clienteOptional = clienteController.buscarPorCpf(cpf);

        if (clienteOptional.isPresent()){
            Cliente cliente = clienteOptional.get();

            System.out.println("Cliente Encontrado!!");

            System.out.println("\nPedidos de " + cliente.getNome() + ":");
            List<Pedido> pedidosDoCliente = cliente.getPedidos();

            if (pedidosDoCliente.isEmpty()) {
                System.out.println("Este cliente ainda não possui pedidos cadastrados.");
            } else {
                pedidosDoCliente.forEach(System.out::println);
            }

        } else {
            System.out.println("Erro: Nenhum cliente cadastrado com o CPF " + cpf);
        }
    }


    private void menuIncluirEndereco () {
        System.out.println("\n--- NOVO ENDEREÇO ---");


        String cpfCliente = lerEntradaValidaString("CPF do Cliente");

        String rua = lerEntradaValidaString("Rua");

        String numero = lerEntradaValidaString("Número");

        String cidade = lerEntradaValidaString("Cidade");

        String estado = lerEntradaValidaString("Estado");

        String cep = lerEntradaValidaString("CEP");

        String resposta = enderecoController.cadastrar(rua, numero, cidade, estado, cep, cpfCliente);
        System.out.println(resposta);
    }

    private void menuPesquisarEnderecosPorCliente () {
        System.out.println("\n--- ENDEREÇOS DO CLIENTE ---");


        String cpfCliente = lerEntradaValidaString("Digite o CPF do cliente");

        List<Endereco> enderecos = enderecoController.listar(cpfCliente);

        if (enderecos.isEmpty()) {
                System.out.println("Nenhum endereço localizado para este cliente.");
        } else {
                enderecos.forEach(System.out::println);
        }
    }

    private void menuConsultarTodosEnderecos () {
        System.out.println("\n--- TODOS OS ENDEREÇOS SALVOS ---");
        List<Endereco> todosEnderecos = enderecoController.listarTodos();

        if (todosEnderecos.isEmpty()) {
                System.out.println("Nenhum endereço gravado no sistema.");
        } else {
                todosEnderecos.forEach(System.out::println);
        }
    }

    private void menuExportarPedidos(){
        System.out.println("\n--- EXPORTAR PEDIDOS PARA CSV ---");

        String caminho = lerEntradaValidaString("Caminho/Nome do arquivo (ex: relatorios/pedidos.csv)");

        String resposta = pedidoController.exportarRelatorio(caminho);

        System.out.println(resposta);
    }

    private void menuProcessamentoParalelo(){
        System.out.println("\n--- INICIANDO SIMULAÇÃO ASSÍNCRONA ---");
        String resposta = pedidoController.simularProcessamentoParalelo();

        System.out.println(resposta);
        System.out.println("Pode continuar a navegação");
    }

    private void menuCancelarPedido() {
        System.out.println("\n--- CANCELAR PEDIDO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        System.out.println(pedidoController.cancelar(pedidoId));
    }

    private void menuAvancarStatusPedido() {
        System.out.println("\n--- AVANÇAR STATUS DO PEDIDO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        System.out.println(pedidoController.avancarStatus(pedidoId));
    }

    private void menuRegistrarPagamento() {
        System.out.println("\n--- REGISTRAR PAGAMENTO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        FormaPagamento[] formas = FormaPagamento.values();
        for (int i = 0; i < formas.length; i++) {
            System.out.println((i + 1) + ": " + formas[i]);
        }

        int opcao = lerEntradaValidaNum("Forma de pagamento");
        if (opcao < 1 || opcao > formas.length) {
            System.out.println("Forma de pagamento inválida.");
            return;
        }
        System.out.println(pedidoController.registrarPagamento(pedidoId, formas[opcao - 1]));
    }

    private void menuAtualizarStatusPagamento() {
        System.out.println("\n--- ATUALIZAR STATUS DO PAGAMENTO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        System.out.println("1: Aprovar");
        System.out.println("2: Recusar");
        int opcao = lerEntradaValidaNum("Resultado do pagamento");
        if (opcao == 1) {
            System.out.println(pedidoController.atualizarStatusPagamento(pedidoId, StatusPagamento.APROVADO));
        } else if (opcao == 2) {
            System.out.println(pedidoController.atualizarStatusPagamento(pedidoId, StatusPagamento.RECUSADO));
        } else {
            System.out.println("Resultado do pagamento inválido.");
        }
    }

    private void menuConsultarPagamentos() {
        System.out.println("\n--- PAGAMENTOS DO PEDIDO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        pedidoController.buscarPorId(pedidoId).ifPresentOrElse(pedido -> {
            if (pedido.getPagamentos().isEmpty()) {
                System.out.println("Este pedido ainda não possui pagamentos.");
            } else {
                for (Pagamento pagamento : pedido.getPagamentos()) {
                    System.out.println(pagamento);
                }
            }
        }, () -> System.out.println("Nenhum pedido encontrado com o ID " + pedidoId + "."));
    }

    private void menuPesquisarPedido() {
        System.out.println("\n--- PESQUISAR PEDIDO ---");
        String pedidoId = lerEntradaValidaString("ID do Pedido");
        pedidoController.buscarPorId(pedidoId)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Nenhum pedido encontrado com o ID " + pedidoId + "."));
    }

    private void menuCriarBonecos(){
        System.out.println("\n--- INICIANDO CATALOGO DE BONECOS ---");

        System.out.println("\n---Novo Boneco: ");

        String nome = lerEntradaValidaString("Nome");

        String categoria = lerEntradaValidaString("Categoria");

        System.out.print("Valor: ");
        try {
            String valorTexto = scanner.nextLine().replace(",", ".");
            BigDecimal preco = new BigDecimal(valorTexto);
            String resposta = bonecoController.cadastrarBoneco(nome, preco, categoria);

            System.out.println(resposta);

        } catch (NumberFormatException e) {
            System.out.println("Erro: O valor digitado é inválido.");
        }

    }

    private void menuExibirBoneco(){
        System.out.println("--- BONECOS DO CATALOGO ---");
        List<Boneco> todosBonecos = bonecoController.listarTodos();

        if (todosBonecos.isEmpty()){
            System.out.println("Catalogo de Bonecos está vazio");

        } else {
            todosBonecos.forEach(System.out::println);
        }
    }

    private void menuAdicionarEstoque() {
        System.out.println("--- Adicionar Quantidade de Bonecos ---");


            int quantidade = lerEntradaValidaNum("Quantidade");


            String id = lerEntradaValidaString("Id do Boneco");

            String resposta = bonecoController.adicionarQuantidade(id, quantidade);
            System.out.println(resposta);
    }

    public String lerEntradaValidaString(String campo) throws NoSuchElementException {
        while (true) {
            System.out.print(campo + ": ");


            if (!scanner.hasNextLine()) {
                throw new NoSuchElementException("Fluxo de entrada interrompido ou finalizado.");
            }
            String entrada = scanner.nextLine();

            if (entrada == null){
                System.out.println("O Valor nao Pode Ser Nulo! Tente novamente");
                continue;
            }

            if (entrada.isBlank()){
                System.out.println("Erro: O campo " + campo + " não deve ser vazio. Tente novamente.");
                continue;
            }

            return entrada.trim();
        }
    }

    public Integer  lerEntradaValidaNum(String campo) throws NoSuchElementException {
         while (true) {
            System.out.print(campo + ": ");


             if (!scanner.hasNextLine()) {
                 throw new NoSuchElementException("Fluxo de entrada interrompido ou finalizado.");
             }

             String entrada = scanner.nextLine().trim();

             if (entrada.isEmpty()){
                System.out.println("Erro: O campo " + campo + " não deve ser vazio. Tente novamente.");
                continue;
             }
         
             try {
                int valorNumerico = Integer.parseInt(entrada);
                return valorNumerico;
            
             } catch (NumberFormatException e){
            System.out.println("Erro: A quantidade deve ser um número inteiro válido.");
         }

     }      

    }


    }


