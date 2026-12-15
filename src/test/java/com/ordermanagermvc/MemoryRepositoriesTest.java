package com.ordermanagermvc;

import com.ordermanagermvc.model.entity.Boneco;
import com.ordermanagermvc.model.entity.Cliente;
import com.ordermanagermvc.model.entity.Pedido;
import com.ordermanagermvc.model.repository.MemoryBonecoRepository;
import com.ordermanagermvc.model.repository.MemoryClienteRepository;
import com.ordermanagermvc.model.repository.MemoryPedidoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MemoryRepositoriesTest {
    @Test
    void memoryBonecoRepositoryDeveSalvarListarBuscarEAlterarEstoque() {
        MemoryBonecoRepository repository = new MemoryBonecoRepository();
        Boneco boneco = new Boneco("b1", "Boneco", BigDecimal.TEN, "Ação", 3);

        repository.salvar(boneco);

        assertEquals(List.of(boneco), repository.listarTodos());
        assertEquals(Optional.of(boneco), repository.buscarPorId("b1"));
        assertEquals(Optional.of(3), repository.quantidadeEstoque("b1"));
        assertTrue(repository.buscarPorId("inexistente").isEmpty());
        assertTrue(repository.quantidadeEstoque("inexistente").isEmpty());

        repository.adicionarEstoque("b1", 4);
        assertEquals(7, boneco.getQuantidadeEstoque());
    }

    @Test
    void memoryBonecoRepositoryDeveRejeitarEstoqueDeIdInexistente() {
        MemoryBonecoRepository repository = new MemoryBonecoRepository();
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> repository.adicionarEstoque("inexistente", 2));
        assertEquals("Boneco com o ID informado não foi encontrado.", erro.getMessage());
    }

    @Test
    void memoryClienteRepositoryDeveSalvarListarEBuscarPorCpf() {
        MemoryClienteRepository repository = new MemoryClienteRepository();
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");

        repository.salvar(cliente);

        assertEquals(List.of(cliente), repository.listarTodos());
        assertEquals(Optional.of(cliente), repository.buscarPorCpf("52998224725"));
        assertTrue(repository.buscarPorCpf("11111111111").isEmpty());
    }

    @Test
    void memoryPedidoRepositoryDeveSalvarListarERetornarCopia() {
        MemoryPedidoRepository repository = new MemoryPedidoRepository();
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        Pedido pedido = new Pedido("p1", cliente);

        repository.salvar(pedido);
        List<Pedido> resultado = repository.listarTodos();
        resultado.clear();

        assertEquals(List.of(pedido), repository.listarTodos());
    }
}
