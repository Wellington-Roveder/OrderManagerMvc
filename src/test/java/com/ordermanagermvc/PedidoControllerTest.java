package com.ordermanagermvc;

import com.ordermanagermvc.business.service.PedidoService;
import com.ordermanagermvc.controller.PedidoController;
import com.ordermanagermvc.model.entity.Cliente;
import com.ordermanagermvc.model.entity.Pagamento;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoControllerTest {
    private PedidoService service;
    private PedidoController controller;

    @BeforeEach
    void setUp() {
        service = mock(PedidoService.class);
        controller = new PedidoController(service);
    }

    @Test
    void deveCadastrarPedido() {
        assertEquals("Sucesso: Pedido registrado com sucesso!",
                controller.cadastrar(2, "52998224725", "b1"));
        verify(service).realizarVendaBoneco("52998224725", "b1", 2);
    }

    @Test
    void deveRetornarErrosDoCadastro() {
        doThrow(new IllegalArgumentException("estoque insuficiente"))
                .when(service).realizarVendaBoneco("52998224725", "b1", 10);
        doThrow(new RuntimeException("falha"))
                .when(service).realizarVendaBoneco("52998224725", "b1", 11);

        assertEquals("Erro de validação: estoque insuficiente",
                controller.cadastrar(10, "52998224725", "b1"));
        assertEquals("Erro inesperado: falha",
                controller.cadastrar(11, "52998224725", "b1"));
    }

    @Test
    void deveCancelarAvancarEBuscarPedido() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Pedido pedido = new Pedido("p1", cliente);
        pedido.setStatus(com.ordermanagermvc.model.entity.enums.StatusPedido.PROCESSANDO);
        when(service.buscarPorId("p1")).thenReturn(Optional.of(pedido));
        when(service.obterTodosOsPedidos()).thenReturn(List.of(pedido));
        when(service.avancarStatusPedido("p1")).thenReturn(pedido);

        assertEquals("Sucesso: Pedido cancelado e estoque atualizado.", controller.cancelar("p1"));
        assertEquals("Sucesso: Status atualizado para PROCESSANDO.", controller.avancarStatus("p1"));
        assertEquals(Optional.of(pedido), controller.buscarPorId("p1"));
        assertEquals(List.of(pedido), controller.listar());
        verify(service).cancelarPedido("p1");
    }

    @Test
    void deveListarPedidosPorStatus() {
        Pedido pedido = new Pedido("p1", new Cliente("52998224725", "João", "11987654321", "joao@email.com"));
        when(service.obterPedidosPorStatus(StatusPedido.PENDENTE)).thenReturn(List.of(pedido));

        assertEquals(List.of(pedido), controller.listarPorStatus(StatusPedido.PENDENTE));
        verify(service).obterPedidosPorStatus(StatusPedido.PENDENTE);
    }

    @Test
    void deveRetornarErrosDeCancelamentoEAvanco() {
        doThrow(new IllegalArgumentException("pedido inexistente")).when(service).cancelarPedido("x");
        doThrow(new RuntimeException("falha")).when(service).cancelarPedido("y");
        doThrow(new IllegalArgumentException("já entregue")).when(service).avancarStatusPedido("z");

        assertEquals("Erro de validação: pedido inexistente", controller.cancelar("x"));
        assertEquals("Erro inesperado: falha", controller.cancelar("y"));
        assertEquals("Erro de validação: já entregue", controller.avancarStatus("z"));
    }

    @Test
    void deveRegistrarEAtualizarPagamento() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Pedido pedido = new Pedido("p1", cliente);
        Pagamento pagamento = new Pagamento("pay1", pedido, pedido.valorTotal(), FormaPagamento.PIX);
        when(service.registrarPagamento("p1", FormaPagamento.PIX)).thenReturn(pagamento);
        when(service.atualizarStatusPagamento("p1", StatusPagamento.APROVADO)).thenReturn(pagamento);
        pagamento.setStatus(StatusPagamento.APROVADO);

        assertTrue(controller.registrarPagamento("p1", FormaPagamento.PIX).contains("pay1"));
        assertEquals("Sucesso: Pagamento atualizado para APROVADO.",
                controller.atualizarStatusPagamento("p1", StatusPagamento.APROVADO));
    }

    @Test
    void deveRetornarErrosDePagamento() {
        doThrow(new IllegalArgumentException("forma obrigatória"))
                .when(service).registrarPagamento("p1", null);
        doThrow(new IllegalArgumentException("sem pagamento pendente"))
                .when(service).atualizarStatusPagamento("p1", StatusPagamento.APROVADO);

        assertEquals("Erro de validação: forma obrigatória",
                controller.registrarPagamento("p1", null));
        assertEquals("Erro de validação: sem pagamento pendente",
                controller.atualizarStatusPagamento("p1", StatusPagamento.APROVADO));
    }

    @Test
    void deveValidarERetornarResultadoDaExportacao(@TempDir Path tempDir) throws IOException {
        assertEquals("Erro: O caminho do arquivo não pode ser vazio.",
                controller.exportarRelatorio("  "));

        Path arquivo = tempDir.resolve("pedidos.csv");
        assertEquals("Sucesso: Relatório exportado com sucesso em: " + arquivo,
                controller.exportarRelatorio(arquivo.toString()));
        verify(service).exportarPedidoCsv(arquivo.toString());

        doThrow(new IOException("permissão negada"))
                .when(service).exportarPedidoCsv("/erro");
        assertEquals("Erro ao gerar o arquivo CSV: permissão negada",
                controller.exportarRelatorio("/erro"));
    }

    @Test
    void deveDispararProcessamentoParalelo() {
        assertEquals("Threads de simulação disparadas com sucesso! Verifique o console enquanto navega.",
                controller.simularProcessamentoParalelo());
        verify(service).iniciarProcessamentoAssincrono();
    }
}
