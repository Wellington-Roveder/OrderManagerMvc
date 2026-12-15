package com.ordermanagermvc;

import com.ordermanagermvc.business.frete.TiposFrete;
import com.ordermanagermvc.model.DTOS.TransportadoraRequestDTO;
import com.ordermanagermvc.model.DTOS.TransportadoraResponseDTO;
import com.ordermanagermvc.model.entity.*;
import com.ordermanagermvc.model.entity.enums.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DomainEntitiesTest {
    @Test
    void bonecoDeveProtegerEstoqueNegativoEManterGettersSetters() {
        assertThrows(IllegalArgumentException.class,
                () -> new Boneco("b1", "Boneco", BigDecimal.TEN, "Ação", -1));

        Boneco boneco = new Boneco("b1", "Inicial", BigDecimal.ONE, "Categoria");
        boneco.setUuId("b2");
        boneco.setNome("Novo");
        boneco.setPreco(BigDecimal.TEN);
        boneco.setCategoria("Herói");
        boneco.setQuantidadeEstoque(5);

        assertEquals("b2", boneco.getUuId());
        assertEquals("Novo", boneco.getNome());
        assertEquals(BigDecimal.TEN, boneco.getPreco());
        assertEquals("Herói", boneco.getCategoria());
        assertEquals(5, boneco.getQuantidadeEstoque());
        assertTrue(boneco.toString().contains("Novo"));
    }

    @Test
    void clienteDeveAdicionarPedidosEEnderecosComEqualsPorCpf() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Cliente mesmoCliente = new Cliente("52998224725", "Outro", "11888888888", "outro@email.com");
        Pedido pedido = new Pedido("p1", cliente);
        Endereco endereco = new Endereco("e1", "Rua A", "100", "São Paulo", "SP", "01001-000", cliente);

        cliente.adicionarPedido(pedido);
        cliente.adicionarEndereco(endereco);

        assertEquals(cliente, mesmoCliente);
        assertEquals(cliente.hashCode(), mesmoCliente.hashCode());
        assertEquals(1, cliente.getPedidos().size());
        assertEquals(1, cliente.getEnderecos().size());
        assertThrows(UnsupportedOperationException.class,
                () -> cliente.getPedidos().clear());
        assertTrue(cliente.toString().contains("João"));
    }

    @Test
    void enderecoDeveManterDadosEqualsPorIdESerializacao() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Endereco endereco = new Endereco("e1", "Rua A", "100", "São Paulo", "SP", "01001-000", cliente);
        Endereco mesmoEndereco = new Endereco("e1", "Rua B", "200", "Campinas", "SP", "13010-000", null);

        endereco.setRua("Rua Nova");
        endereco.setNumero("101");
        endereco.setCidade("Guarulhos");
        endereco.setEstado("RJ");
        endereco.setCep("07000-000");

        assertEquals(endereco, mesmoEndereco);
        assertEquals(endereco.hashCode(), mesmoEndereco.hashCode());
        assertEquals("Rua Nova", endereco.getRua());
        assertEquals("101", endereco.getNumero());
        assertEquals("Guarulhos", endereco.getCidade());
        assertEquals("RJ", endereco.getEstado());
        assertEquals("07000-000", endereco.getCep());
        assertEquals(cliente, endereco.getCliente());
        assertTrue(endereco.toString().contains("52998224725"));
    }

    @Test
    void pedidoEItemDevemCalcularTotaisEProtegerColecoes() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Boneco boneco = new Boneco("b1", "Boneco", new BigDecimal("12.50"), "Ação", 5);
        Pedido pedido = new Pedido("p1", cliente);
        ItemPedido item = new ItemPedido(3, boneco.getPreco(), boneco);
        Pagamento pagamento = new Pagamento("pay1", pedido, BigDecimal.ZERO, FormaPagamento.PIX);

        pedido.adicionarItem(item);
        pedido.adicionarPagamento(pagamento);

        assertEquals(new BigDecimal("37.50"), pedido.valorTotal());
        assertEquals(new BigDecimal("37.50"), item.subtotal());
        assertEquals(3, item.getQuantidade());
        assertEquals(boneco, item.getBoneco());
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItems().clear());
        assertThrows(UnsupportedOperationException.class, () -> pedido.getPagamentos().clear());
        assertThrows(NullPointerException.class, () -> pedido.setStatus(null));
        assertThrows(NullPointerException.class, () -> pedido.adicionarPagamento(null));
        assertTrue(pedido.toString().contains("37.50"));
    }

    @Test
    void pagamentoDeveManterDadosEEqualsPorId() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Pedido pedido = new Pedido("p1", cliente);
        Pagamento pagamento = new Pagamento("pay1", pedido, BigDecimal.TEN, FormaPagamento.PIX);
        Pagamento mesmoPagamento = new Pagamento("pay1", pedido, BigDecimal.ONE, FormaPagamento.BOLETO);

        pagamento.setValor(BigDecimal.valueOf(20));
        pagamento.setFormaPagamento(FormaPagamento.CARTAO_CREDITO);
        pagamento.setStatus(StatusPagamento.APROVADO);

        assertEquals(pagamento, mesmoPagamento);
        assertEquals(pagamento.hashCode(), mesmoPagamento.hashCode());
        assertEquals(pedido, pagamento.getPedido());
        assertEquals(new BigDecimal("20"), pagamento.getValor());
        assertEquals(FormaPagamento.CARTAO_CREDITO, pagamento.getFormaPagamento());
        assertEquals(StatusPagamento.APROVADO, pagamento.getStatus());
        assertTrue(pagamento.toString().contains("pay1"));
    }

    @Test
    void transportadoraEDtosDevemManterDados() {
        Transportadora primeira = new Transportadora("Correios", "123", TiposFrete.PAC);
        primeira.setCnpj("456");
        Transportadora mesma = new Transportadora("Outra", "456", TiposFrete.SEDEX);
        primeira.setNome("Nova");
        primeira.setTipoFrete(TiposFrete.SEDEX);

        assertEquals("Nova", primeira.getNome());
        assertEquals("456", primeira.getCnpj());
        assertEquals(TiposFrete.SEDEX, primeira.getTipoFrete());
        assertEquals(primeira, mesma);
        assertTrue(primeira.toString().contains("Nova"));

        TransportadoraRequestDTO request =
                new TransportadoraRequestDTO("Correios", "123", TiposFrete.PAC);
        TransportadoraResponseDTO response =
                new TransportadoraResponseDTO("t1", "Correios", "123", TiposFrete.PAC);
        assertEquals("Correios", request.nome());
        assertEquals("123", response.cnpj());
        assertEquals(TiposFrete.PAC, response.tipoFrete());
    }
}
