package com.ordermanagermvc;

import com.ordermanagermvc.business.service.BonecoService;
import com.ordermanagermvc.controller.BonecoController;
import com.ordermanagermvc.model.entity.Boneco;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BonecoControllerTest {
    private BonecoService service;
    private BonecoController controller;

    @BeforeEach
    void setUp() {
        service = mock(BonecoService.class);
        controller = new BonecoController(service);
    }

    @Test
    void deveCadastrarBoneco() {
        assertEquals("Boneco  Catalogado",
                controller.cadastrarBoneco("Boneco", BigDecimal.TEN, "Ação"));
        verify(service).criarBoneco("Boneco", BigDecimal.TEN, "Ação");
    }

    @Test
    void deveRetornarErroDeValidacaoDoCadastro() {
        doThrow(new IllegalArgumentException("Preço inválido"))
                .when(service).criarBoneco("Boneco", BigDecimal.ZERO, "Ação");
        assertEquals("Erro na criaçaoPreço inválido",
                controller.cadastrarBoneco("Boneco", BigDecimal.ZERO, "Ação"));
    }

    @Test
    void deveRetornarErroInesperadoDoCadastro() {
        doThrow(new RuntimeException("falha"))
                .when(service).criarBoneco("Boneco", BigDecimal.TEN, "Ação");
        assertEquals("Erro inesperadofalha",
                controller.cadastrarBoneco("Boneco", BigDecimal.TEN, "Ação"));
    }

    @Test
    void deveDelegarListagemBuscaEEstoque() {
        Boneco boneco = new Boneco("b1", "Boneco", BigDecimal.TEN, "Ação", 4);
        when(service.obterCatalogo()).thenReturn(List.of(boneco));
        when(service.buscarporUuId("b1")).thenReturn(Optional.of(boneco));
        when(service.quantidadeEstoque("b1")).thenReturn(Optional.of(4));

        assertEquals(List.of(boneco), controller.listarTodos());
        assertEquals(Optional.of(boneco), controller.buscarPorId("b1"));
        assertEquals(Optional.of(4), controller.quantidadeEstoque("b1"));
    }

    @Test
    void deveAdicionarQuantidadeERetornarSucesso() {
        assertEquals("Sucesso quantidade atualizada", controller.adicionarQuantidade("b1", 3));
        verify(service).adicionarQuantidade("b1", 3);
    }

    @Test
    void deveRetornarErroAoAdicionarQuantidade() {
        doThrow(new IllegalArgumentException("quantidade inválida"))
                .when(service).adicionarQuantidade("b1", 0);
        assertEquals("Erro ao adicionar quantidadequantidade inválida",
                controller.adicionarQuantidade("b1", 0));
    }
}
