package com.ordermanagermvc.business.service;

import java.io.IOException;
import java.util.List;

import com.ordermanagermvc.model.entity.Pedido;

public interface PedidoService {
    Pedido realizarVendaBoneco(String cpfCliente, String bonecoId, int quantidade);
    void cancelarPedido(String pedidoId);
    List<Pedido> obterTodosOsPedidos();
    void exportarPedidoCsv(String caminhoArquivo) throws IOException;
    void iniciarProcessamentoAssincrono();

}