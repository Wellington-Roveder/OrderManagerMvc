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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

}
