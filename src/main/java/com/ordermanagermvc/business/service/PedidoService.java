package com.ordermanagermvc.business.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import com.ordermanagermvc.model.entity.Pagamento;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPedido;

public interface PedidoService {
    Pedido realizarVendaBoneco(String cpfCliente, String bonecoId, int quantidade);
    void cancelarPedido(String pedidoId);
    Pedido avancarStatusPedido(String pedidoId);
    Pagamento registrarPagamento(String pedidoId, FormaPagamento formaPagamento);
    Pagamento atualizarStatusPagamento(String pedidoId, StatusPagamento status);
    List<Pedido> obterTodosOsPedidos();
    List<Pedido> obterPedidosPorStatus(StatusPedido status);
    Optional<Pedido> buscarPorId(String pedidoId);
    void exportarPedidoCsv(String caminhoArquivo) throws IOException;
    void iniciarProcessamentoAssincrono();

}