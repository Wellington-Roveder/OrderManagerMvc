package com.ordermanagermvc.business.impl;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ordermanagermvc.business.service.BonecoService;
import com.ordermanagermvc.business.service.ClienteService;
import com.ordermanagermvc.business.service.PedidoService;
import com.ordermanagermvc.model.entity.Boneco;
import com.ordermanagermvc.model.entity.Cliente;
import com.ordermanagermvc.model.entity.ItemPedido;
import com.ordermanagermvc.model.entity.Pagamento;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPedido;
import com.ordermanagermvc.model.repository.PedidoRepository;
import java.math.BigDecimal;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final BonecoService bonecoService;
    private static final String CSV_HEADER = "ID;ClienteID;Total;Status";
    private static final String CSV_LINE_FORMAT = "%s;%s;%s;%s";





    public PedidoServiceImpl(PedidoRepository pedidoRepository, ClienteService clienteService, BonecoService bonecoService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.bonecoService = bonecoService;
    }

    @Override
    public Pedido realizarVendaBoneco(String cpfCliente, String bonecoId, int quantidade){
        if(quantidade <= 0){
            throw new IllegalArgumentException("Erro: quantidade deve ser maior que zero!!");
        }

        Cliente cliente = clienteService.buscarPorCpf(cpfCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com o CPF: " + cpfCliente));

        Boneco boneco = bonecoService.buscarporUuId(bonecoId)
                .orElseThrow(() -> new IllegalArgumentException("Boneco não encontrado com o Id " + bonecoId));

        if(boneco.getQuantidadeEstoque() < quantidade){
            throw new IllegalArgumentException("Estoque insuficiente. Disponível: " + boneco.getQuantidadeEstoque());
        }

        boneco.setQuantidadeEstoque(boneco.getQuantidadeEstoque() - quantidade);


        ItemPedido itemPedido = new ItemPedido(quantidade, boneco.getPreco(), boneco);

        String uuidRandom = UUID.randomUUID().toString();
        Pedido novoPedido = new Pedido(uuidRandom, cliente);

        novoPedido.adicionarItem(itemPedido);
        cliente.adicionarPedido(novoPedido);

        pedidoRepository.salvar(novoPedido);
        return novoPedido;

    }

    @Override
    public void cancelarPedido(String pedidoId) {
        Pedido pedido = pedidoRepository.listarTodos().stream()
                .filter(p -> p.getUuId().equals(pedidoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com o ID: " + pedidoId));

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new IllegalArgumentException("Este pedido já foi cancelado.");
        }

        if (pedido.getStatus() == StatusPedido.ENVIADO || pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new IllegalArgumentException("Não é possível cancelar um pedido que já foi enviado.");
        }

        for (ItemPedido item : pedido.getItems()) {
            Boneco boneco = item.getBoneco();
            boneco.setQuantidadeEstoque(boneco.getQuantidadeEstoque() + item.getQuantidade());
        }
        pedido.getPagamentos().stream()
                .filter(pagamento -> pagamento.getStatus() == StatusPagamento.PENDENTE
                        || pagamento.getStatus() == StatusPagamento.APROVADO)
                .forEach(pagamento -> pagamento.setStatus(StatusPagamento.CANCELADO));
        pedido.setStatus(StatusPedido.CANCELADO);
    }

    @Override
    public Pedido avancarStatusPedido(String pedidoId) {
        Pedido pedido = pedidoRepository.listarTodos().stream()
                .filter(p -> p.getUuId().equals(pedidoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com o ID: " + pedidoId));

        if (pedido.getStatus() == StatusPedido.PENDENTE
                && pedido.getPagamentos().stream().noneMatch(
                        pagamento -> pagamento.getStatus() == StatusPagamento.APROVADO)) {
            throw new IllegalArgumentException("O pagamento precisa ser aprovado antes de processar o pedido.");
        }

        switch (pedido.getStatus()) {
            case PENDENTE -> pedido.setStatus(StatusPedido.PROCESSANDO);
            case PROCESSANDO -> pedido.setStatus(StatusPedido.ENVIADO);
            case ENVIADO -> pedido.setStatus(StatusPedido.ENTREGUE);
            case ENTREGUE -> throw new IllegalArgumentException("Este pedido já foi entregue.");
            case CANCELADO -> throw new IllegalArgumentException("Não é possível avançar um pedido cancelado.");
        }

        return pedido;
    }

    @Override
    public Pagamento registrarPagamento(String pedidoId, FormaPagamento formaPagamento) {
        if (formaPagamento == null) {
            throw new IllegalArgumentException("A forma de pagamento é obrigatória.");
        }

        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalArgumentException("Só é possível registrar pagamento para pedidos pendentes.");
        }

        boolean pagamentoEmAberto = pedido.getPagamentos().stream()
                .anyMatch(pagamento -> pagamento.getStatus() == StatusPagamento.PENDENTE
                        || pagamento.getStatus() == StatusPagamento.APROVADO);
        if (pagamentoEmAberto) {
            throw new IllegalArgumentException("O pedido já possui um pagamento pendente ou aprovado.");
        }

        Pagamento pagamento = new Pagamento(
                UUID.randomUUID().toString(), pedido, pedido.valorTotal(), formaPagamento);
        pedido.adicionarPagamento(pagamento);
        return pagamento;
    }

    @Override
    public Pagamento atualizarStatusPagamento(String pedidoId, StatusPagamento status) {
        if (status != StatusPagamento.APROVADO && status != StatusPagamento.RECUSADO) {
            throw new IllegalArgumentException("O pagamento só pode ser aprovado ou recusado.");
        }

        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalArgumentException("Só é possível atualizar pagamento de pedidos pendentes.");
        }

        Pagamento pagamento = pedido.getPagamentos().stream()
                .filter(item -> item.getStatus() == StatusPagamento.PENDENTE)
                .reduce((first, second) -> second)
                .orElseThrow(() -> new IllegalArgumentException("Não há pagamento pendente para este pedido."));
        pagamento.setStatus(status);
        return pagamento;
    }

    private Pedido buscarPedido(String pedidoId) {
        return pedidoRepository.listarTodos().stream()
                .filter(pedido -> pedido.getUuId().equals(pedidoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com o ID: " + pedidoId));
    }

    @Override
    public List<Pedido> obterTodosOsPedidos() {
        return pedidoRepository.listarTodos();
    }

    @Override
    public List<Pedido> obterPedidosPorStatus(StatusPedido status) {
        if (status == null) {
            throw new IllegalArgumentException("O status do pedido é obrigatório.");
        }
        return pedidoRepository.listarTodos().stream()
                .filter(pedido -> pedido.getStatus() == status)
                .toList();
    }

    @Override
    public Optional<Pedido> buscarPorId(String pedidoId) {
        return pedidoRepository.listarTodos().stream()
                .filter(pedido -> pedido.getUuId().equals(pedidoId))
                .findFirst();
    }

    @Override
    public void exportarPedidoCsv(String caminhoArquivo) throws IOException {
            List<Pedido> pedidos = pedidoRepository.listarTodos();

            Path path = Paths.get(caminhoArquivo);

            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            try (BufferedWriter writer = Files.newBufferedWriter(path)){
                writer.write(CSV_HEADER);
                writer.newLine();


                for (Pedido p : pedidos){
                    String cpf = p.getCliente() != null ? p.getCliente().getCpf() : "N/A";
                    BigDecimal total = p.valorTotal() != null ? p.valorTotal() : BigDecimal.ZERO;
                    String status = p.getStatus().name();

                    String linha = String.format(CSV_LINE_FORMAT, p.getUuId(), cpf, total, status);
                    writer.write(linha);
                    writer.newLine();
                }
            }

    }

    @Override
    public void iniciarProcessamentoAssincrono() {

        ExecutorService pool = Executors.newFixedThreadPool(2);

        PedidoProcessor tarefa1 = new PedidoProcessor("Lote de Pedidos #01 (Sudeste)");
        PedidoProcessor tarefa2 = new PedidoProcessor("Lote de Pedidos #02 (Nordeste)");
        PedidoProcessor tarefa3 = new PedidoProcessor("Lote de Pedidos #03 (Centro-Oeste)");
        PedidoProcessor tarefa4 = new PedidoProcessor("Lote de Pedidos #04 (Sul)");

        pool.submit(tarefa1);
        pool.submit(tarefa2);
        pool.submit(tarefa3);
        pool.submit(tarefa4);

        pool.shutdown();


    }
}
