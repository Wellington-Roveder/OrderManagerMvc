package com.ordermanagermvc;

import com.ordermanagermvc.business.impl.BonecoServiceImpl;
import com.ordermanagermvc.model.entity.Boneco;
import com.ordermanagermvc.model.repository.BonecoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BonecoServiceImplTest {
    private BonecoRepository repository;
    private BonecoServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(BonecoRepository.class);
        service = new BonecoServiceImpl(repository);
    }

    @Test
    void deveCriarBonecoComEstoqueInicialZerado() {
        service.criarBoneco("Homem de Ferro", new BigDecimal("99.90"), "Herói");

        ArgumentCaptor<Boneco> captor = ArgumentCaptor.forClass(Boneco.class);
        verify(repository).salvar(captor.capture());
        Boneco boneco = captor.getValue();
        assertFalse(boneco.getUuId().isBlank());
        assertEquals("Homem de Ferro", boneco.getNome());
        assertEquals(new BigDecimal("99.90"), boneco.getPreco());
        assertEquals("Herói", boneco.getCategoria());
        assertEquals(0, boneco.getQuantidadeEstoque());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarNomeVazio(String nome) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> service.criarBoneco(nome, BigDecimal.TEN, "Herói"));
        assertEquals("O nome do boneco não pode estar em branco.", erro.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void deveRejeitarPrecoNulo() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> service.criarBoneco("Boneco", null, "Herói"));
        assertEquals("O preço do boneco não pode ser nulo.", erro.getMessage());
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0})
    void deveRejeitarPrecoNaoPositivo(double valor) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> service.criarBoneco("Boneco", BigDecimal.valueOf(valor), "Herói"));
        assertEquals("O preço do boneco deve ser maior que zero.", erro.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void deveListarCatalogo() {
        Boneco boneco = new Boneco("b1", "Boneco", BigDecimal.TEN, "Ação", 2);
        when(repository.listarTodos()).thenReturn(List.of(boneco));
        assertEquals(List.of(boneco), service.obterCatalogo());
    }

    @Test
    void deveBuscarPorIdNaoVazio() {
        Boneco boneco = new Boneco("b1", "Boneco", BigDecimal.TEN, "Ação");
        when(repository.buscarPorId("b1")).thenReturn(Optional.of(boneco));
        assertEquals(Optional.of(boneco), service.buscarporUuId("b1"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void naoDeveConsultarIdNuloOuEmBranco(String id) {
        assertTrue(service.buscarporUuId(id).isEmpty());
        assertTrue(service.quantidadeEstoque(id).isEmpty());
        verifyNoInteractions(repository);
    }

    @Test
    void deveConsultarEstoque() {
        when(repository.quantidadeEstoque("b1")).thenReturn(Optional.of(7));
        assertEquals(Optional.of(7), service.quantidadeEstoque("b1"));
    }

    @Test
    void deveAdicionarEstoque() {
        service.adicionarQuantidade("b1", 5);
        verify(repository).adicionarEstoque("b1", 5);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -2})
    void deveRejeitarQuantidadeInvalida(int quantidade) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> service.adicionarQuantidade("b1", quantidade));
        assertEquals("Erro: quantidade deve ser maior que zero!!", erro.getMessage());
        verifyNoInteractions(repository);
    }
}
