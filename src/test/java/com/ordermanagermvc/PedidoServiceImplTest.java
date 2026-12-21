package com.ordermanagermvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.ordermanagermvc.business.impl.PedidoServiceImpl;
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
import java.util.List;
import java.util.Optional;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;



public class PedidoServiceImplTest {
      private PedidoService pedidoService;
      private PedidoRepository pedidoRepository;
      private ClienteService clienteService;
      private BonecoService bonecoService;

      

      @BeforeEach
      void setUp(){
          pedidoRepository = mock(PedidoRepository.class);
          clienteService  = mock(ClienteService.class);
          bonecoService = mock(BonecoService.class);
          pedidoService  = new PedidoServiceImpl(pedidoRepository, clienteService, bonecoService);

      }

      @ParameterizedTest
      @ValueSource(ints = {-3,-1,0})
      void deveRejeitarVendaQuandoQuantidadeNegativa(int quantidadeInvalida){
            String cpfCliente = "52998224725";
            String bonecoId = "uuid-boneco-123";
            

            IllegalArgumentException vx = assertThrows(IllegalArgumentException.class, () -> {
                  pedidoService.realizarVendaBoneco(cpfCliente, bonecoId, quantidadeInvalida);
            });
            
            assertEquals("Erro: quantidade deve ser maior que zero!!", vx.getMessage());
            verifyNoInteractions(pedidoRepository,clienteService,bonecoService);

      }

      @Test
      void deveCancelarPedidoEReporEstoque() {
            Boneco boneco = new Boneco("uuid-boneco-123", "Boneco", BigDecimal.TEN, "Ação", 3);
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.adicionarItem(new ItemPedido(2, BigDecimal.TEN, boneco));
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));
            Pagamento pagamento = pedidoService.registrarPagamento(pedido.getUuId(), FormaPagamento.PIX);

            pedidoService.cancelarPedido(pedido.getUuId());

            assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
            assertEquals(5, boneco.getQuantidadeEstoque());
            assertEquals(StatusPagamento.CANCELADO, pagamento.getStatus());
      }

      @Test
      void naoDevePermitirCancelarPedidoMaisDeUmaVez() {
            Boneco boneco = new Boneco("uuid-boneco-123", "Boneco", BigDecimal.TEN, "Ação", 3);
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.adicionarItem(new ItemPedido(2, BigDecimal.TEN, boneco));
            pedido.setStatus(StatusPedido.CANCELADO);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.cancelarPedido(pedido.getUuId()));

            assertEquals("Este pedido já foi cancelado.", erro.getMessage());
            assertEquals(3, boneco.getQuantidadeEstoque());
      }

      @Test
      void naoDeveCancelarPedidoEnviado() {
            Boneco boneco = new Boneco("uuid-boneco-123", "Boneco", BigDecimal.TEN, "Ação", 3);
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.adicionarItem(new ItemPedido(2, BigDecimal.TEN, boneco));
            pedido.setStatus(StatusPedido.ENVIADO);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.cancelarPedido(pedido.getUuId()));

            assertEquals("Não é possível cancelar um pedido que já foi enviado.", erro.getMessage());
            assertEquals(3, boneco.getQuantidadeEstoque());
      }

      @Test
      void deveBuscarPedidoPorId() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            assertEquals(Optional.of(pedido), pedidoService.buscarPorId("pedido-123"));
      }

      @Test
      void deveRetornarVazioQuandoPedidoNaoForEncontrado() {
            when(pedidoRepository.listarTodos()).thenReturn(List.of());

            assertTrue(pedidoService.buscarPorId("pedido-inexistente").isEmpty());
      }

      @Test
      void deveAvancarStatusDoPedidoEmCadaEtapa() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));
            pedidoService.registrarPagamento(pedido.getUuId(), FormaPagamento.PIX);
            pedidoService.atualizarStatusPagamento(pedido.getUuId(), StatusPagamento.APROVADO);

            assertEquals(StatusPedido.PROCESSANDO, pedidoService.avancarStatusPedido(pedido.getUuId()).getStatus());
            assertEquals(StatusPedido.ENVIADO, pedidoService.avancarStatusPedido(pedido.getUuId()).getStatus());
            assertEquals(StatusPedido.ENTREGUE, pedidoService.avancarStatusPedido(pedido.getUuId()).getStatus());
      }

      @Test
      void deveRegistrarPagamentoComValorTotalDoPedido() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Boneco boneco = new Boneco("boneco-123", "Boneco", BigDecimal.TEN, "Ação", 3);
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.adicionarItem(new ItemPedido(2, BigDecimal.TEN, boneco));
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            Pagamento pagamento = pedidoService.registrarPagamento(pedido.getUuId(), FormaPagamento.PIX);

            assertEquals(new BigDecimal("20"), pagamento.getValor());
            assertEquals(StatusPagamento.PENDENTE, pagamento.getStatus());
            assertEquals(FormaPagamento.PIX, pagamento.getFormaPagamento());
            assertEquals(List.of(pagamento), pedido.getPagamentos());
      }

      @Test
      void devePermitirNovaTentativaAposPagamentoRecusado() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));
            Pagamento tentativaAnterior = pedidoService.registrarPagamento(pedido.getUuId(), FormaPagamento.BOLETO);

            pedidoService.atualizarStatusPagamento(pedido.getUuId(), StatusPagamento.RECUSADO);
            Pagamento novaTentativa = pedidoService.registrarPagamento(pedido.getUuId(), FormaPagamento.CARTAO_CREDITO);

            assertEquals(StatusPagamento.RECUSADO, tentativaAnterior.getStatus());
            assertEquals(StatusPagamento.PENDENTE, novaTentativa.getStatus());
            assertEquals(2, pedido.getPagamentos().size());
      }

      @Test
      void naoDeveAvancarPedidoSemPagamentoAprovado() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.avancarStatusPedido(pedido.getUuId()));

            assertEquals("O pagamento precisa ser aprovado antes de processar o pedido.", erro.getMessage());
            assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
      }

      @Test
      void naoDeveAvancarPedidoEntregue() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.setStatus(StatusPedido.ENTREGUE);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.avancarStatusPedido(pedido.getUuId()));

            assertEquals("Este pedido já foi entregue.", erro.getMessage());
      }

      @Test
      void naoDeveAvancarPedidoCancelado() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.setStatus(StatusPedido.CANCELADO);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.avancarStatusPedido(pedido.getUuId()));

            assertEquals("Não é possível avançar um pedido cancelado.", erro.getMessage());
      }

      @Test
      void deveRealizarVendaAtualizarEstoqueAdicionarPedidoAoClienteESalvar() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Boneco boneco = new Boneco("boneco-123", "Boneco", BigDecimal.TEN, "Ação", 5);
            when(clienteService.buscarPorCpf("52998224725")).thenReturn(Optional.of(cliente));
            when(bonecoService.buscarporUuId("boneco-123")).thenReturn(Optional.of(boneco));

            Pedido pedido = pedidoService.realizarVendaBoneco("52998224725", "boneco-123", 2);

            assertEquals(3, boneco.getQuantidadeEstoque());
            assertEquals(1, pedido.getItems().size());
            assertEquals(1, cliente.getPedidos().size());
            assertEquals(pedido, cliente.getPedidos().get(0));
            verify(pedidoRepository).salvar(pedido);
      }

      @Test
      void naoDeveRealizarVendaSemCliente() {
            when(clienteService.buscarPorCpf("52998224725")).thenReturn(Optional.empty());

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.realizarVendaBoneco("52998224725", "boneco-123", 1));

            assertEquals("Cliente não encontrado com o CPF: 52998224725", erro.getMessage());
            verifyNoInteractions(pedidoRepository, bonecoService);
      }

      @Test
      void naoDeveRealizarVendaSemBoneco() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            when(clienteService.buscarPorCpf("52998224725")).thenReturn(Optional.of(cliente));
            when(bonecoService.buscarporUuId("boneco-123")).thenReturn(Optional.empty());

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.realizarVendaBoneco("52998224725", "boneco-123", 1));

            assertEquals("Boneco não encontrado com o Id boneco-123", erro.getMessage());
            verify(pedidoRepository, never()).salvar(any());
      }

      @Test
      void naoDeveRealizarVendaSemEstoqueSuficiente() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Boneco boneco = new Boneco("boneco-123", "Boneco", BigDecimal.TEN, "Ação", 1);
            when(clienteService.buscarPorCpf("52998224725")).thenReturn(Optional.of(cliente));
            when(bonecoService.buscarporUuId("boneco-123")).thenReturn(Optional.of(boneco));

            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.realizarVendaBoneco("52998224725", "boneco-123", 2));

            assertEquals("Estoque insuficiente. Disponível: 1", erro.getMessage());
            assertEquals(1, boneco.getQuantidadeEstoque());
            verify(pedidoRepository, never()).salvar(any());
      }

      @Test
      void deveRejeitarOperacoesComPedidoInexistente() {
            when(pedidoRepository.listarTodos()).thenReturn(List.of());

            assertEquals("Pedido não encontrado com o ID: inexistente",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.cancelarPedido("inexistente")).getMessage());
            assertEquals("Pedido não encontrado com o ID: inexistente",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.avancarStatusPedido("inexistente")).getMessage());
            assertEquals("Pedido não encontrado com o ID: inexistente",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.registrarPagamento("inexistente", FormaPagamento.PIX)).getMessage());
            assertEquals("Pedido não encontrado com o ID: inexistente",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.atualizarStatusPagamento("inexistente", StatusPagamento.APROVADO)).getMessage());
      }

      @Test
      void deveRejeitarFormaPagamentoNulaEPagamentoEmAberto() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            assertEquals("A forma de pagamento é obrigatória.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.registrarPagamento("pedido-123", null)).getMessage());

            pedidoService.registrarPagamento("pedido-123", FormaPagamento.PIX);
            assertEquals("O pedido já possui um pagamento pendente ou aprovado.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.registrarPagamento("pedido-123", FormaPagamento.BOLETO)).getMessage());
      }

      @Test
      void deveRejeitarStatusPagamentoInvalidoEAtualizacaoSemPagamentoPendente() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            assertEquals("O pagamento só pode ser aprovado ou recusado.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.atualizarStatusPagamento("pedido-123", StatusPagamento.PENDENTE)).getMessage());

            assertEquals("Não há pagamento pendente para este pedido.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.atualizarStatusPagamento("pedido-123", StatusPagamento.APROVADO)).getMessage());

            pedidoService.registrarPagamento("pedido-123", FormaPagamento.PIX);
            pedido.setStatus(StatusPedido.PROCESSANDO);
            assertEquals("Só é possível atualizar pagamento de pedidos pendentes.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.atualizarStatusPagamento("pedido-123", StatusPagamento.RECUSADO)).getMessage());
      }

      @Test
      void naoDeveRegistrarPagamentoParaPedidoNaoPendente() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.setStatus(StatusPedido.PROCESSANDO);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            assertEquals("Só é possível registrar pagamento para pedidos pendentes.",
                    assertThrows(IllegalArgumentException.class,
                            () -> pedidoService.registrarPagamento("pedido-123", FormaPagamento.PIX)).getMessage());
      }

      @Test
      void deveObterTodosOsPedidos(@TempDir Path tempDir) throws Exception {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Boneco boneco = new Boneco("boneco-123", "Boneco", BigDecimal.TEN, "Ação", 3);
            Pedido pedido = new Pedido("pedido-123", cliente);
            pedido.adicionarItem(new ItemPedido(2, BigDecimal.TEN, boneco));
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pedido));

            assertEquals(List.of(pedido), pedidoService.obterTodosOsPedidos());

            Path arquivo = tempDir.resolve("relatorios").resolve("pedidos.csv");
            pedidoService.exportarPedidoCsv(arquivo.toString());
            String csv = Files.readString(arquivo);
            assertTrue(csv.contains("ID;ClienteID;Total;Status"));
            assertTrue(csv.contains("pedido-123;52998224725;20;PENDENTE"));
      }

      @Test
      void deveFiltrarPedidosPorStatus() {
            Cliente cliente = new Cliente("52998224725", "Cliente", "11999999999", "cliente@email.com");
            Pedido pendente = new Pedido("pedido-pendente", cliente);
            Pedido enviado = new Pedido("pedido-enviado", cliente);
            enviado.setStatus(StatusPedido.ENVIADO);
            when(pedidoRepository.listarTodos()).thenReturn(List.of(pendente, enviado));

            assertEquals(List.of(enviado), pedidoService.obterPedidosPorStatus(StatusPedido.ENVIADO));
            assertEquals(List.of(), pedidoService.obterPedidosPorStatus(StatusPedido.CANCELADO));
      }

      @Test
      void deveRejeitarFiltroComStatusNulo() {
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> pedidoService.obterPedidosPorStatus(null));

            assertEquals("O status do pedido é obrigatório.", erro.getMessage());
      }

}
