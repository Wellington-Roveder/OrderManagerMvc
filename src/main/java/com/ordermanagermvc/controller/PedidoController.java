package com.ordermanagermvc.controller;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.util.List;
import java.util.Optional;
import com.ordermanagermvc.business.service.PedidoService;
import com.ordermanagermvc.model.entity.Pagamento;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPedido;

public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    public String cadastrar(int quantidade, String cpfCliente, String bonecoId) {
        try {
            service.realizarVendaBoneco(cpfCliente, bonecoId, quantidade);
            return "Sucesso: Pedido registrado com sucesso!";
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        }
        catch (Exception e) {
            return "Erro inesperado: " + e.getMessage();
        }
    }

    public List<Pedido> listar() {
        return service.obterTodosOsPedidos();
    }

    public List<Pedido> listarPorStatus(StatusPedido status) {
        return service.obterPedidosPorStatus(status);
    }

    public Optional<Pedido> buscarPorId(String pedidoId) {
        return service.buscarPorId(pedidoId);
    }

    public String cancelar(String pedidoId) {
        try {
            service.cancelarPedido(pedidoId);
            return "Sucesso: Pedido cancelado e estoque atualizado.";
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro inesperado: " + e.getMessage();
        }
    }

    public String avancarStatus(String pedidoId) {
        try {
            Pedido pedido = service.avancarStatusPedido(pedidoId);
            return "Sucesso: Status atualizado para " + pedido.getStatus() + ".";
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro inesperado: " + e.getMessage();
        }
    }

    public String registrarPagamento(String pedidoId, FormaPagamento formaPagamento) {
        try {
            Pagamento pagamento = service.registrarPagamento(pedidoId, formaPagamento);
            return "Sucesso: Pagamento " + pagamento.getUuId() + " registrado no valor de R$ "
                    + pagamento.getValor() + " com status " + pagamento.getStatus() + ".";
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro inesperado: " + e.getMessage();
        }
    }

    public String atualizarStatusPagamento(String pedidoId, StatusPagamento status) {
        try {
            Pagamento pagamento = service.atualizarStatusPagamento(pedidoId, status);
            return "Sucesso: Pagamento atualizado para " + pagamento.getStatus() + ".";
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro inesperado: " + e.getMessage();
        }
    }

    public String exportarRelatorio(String caminhoArquivo) {
        if (caminhoArquivo == null || caminhoArquivo.trim().isEmpty()) {
            return "Erro: O caminho do arquivo não pode ser vazio.";
        }
        try {
            service.exportarPedidoCsv(caminhoArquivo);
            return "Sucesso: Relatório exportado com sucesso em: " + caminhoArquivo;
        } catch (IOException e) {
            return "Erro ao gerar o arquivo CSV: " + e.getMessage();
        } catch (InvalidPathException e){
            return "O caminho informado é inválido. Detalhes: " + e.getReason();
        }
    }

    public String simularProcessamentoParalelo(){
        service.iniciarProcessamentoAssincrono();
        return "Threads de simulação disparadas com sucesso! Verifique o console enquanto navega.";
    }
}
