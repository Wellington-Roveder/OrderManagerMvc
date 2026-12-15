package com.ordermanagermvc;

import com.ordermanagermvc.business.service.ClienteService;
import com.ordermanagermvc.controller.ClienteController;
import com.ordermanagermvc.model.entity.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteControllerTest {
    private ClienteService service;
    private ClienteController controller;

    @BeforeEach
    void setUp() {
        service = mock(ClienteService.class);
        controller = new ClienteController(service);
    }

    @Test
    void deveCadastrarERetornarSucesso() {
        assertEquals("Sucesso: Cliente registrado com sucesso!",
                controller.cadastrar("52998224725", "João", "11987654321", "joao@email.com"));
        verify(service).criarCliente("52998224725", "João", "11987654321", "joao@email.com");
    }

    @Test
    void deveRetornarErroDeValidacao() {
        doThrow(new IllegalArgumentException("Nome inválido"))
                .when(service).criarCliente("52998224725", "Jo", "11987654321", "joao@email.com");
        assertEquals("Erro de validação: Nome inválido",
                controller.cadastrar("52998224725", "Jo", "11987654321", "joao@email.com"));
    }

    @Test
    void deveRetornarErroInesperado() {
        doThrow(new RuntimeException("falha"))
                .when(service).criarCliente(anyString(), anyString(), anyString(), anyString());
        assertEquals("Erro inesperado: falha",
                controller.cadastrar("52998224725", "João", "11987654321", "joao@email.com"));
    }

    @Test
    void deveListarEBuscarClientes() {
        Cliente cliente = new Cliente("52998224725", "João", "11987654321", "joao@email.com");
        when(service.obterTodosOsClientes()).thenReturn(List.of(cliente));
        when(service.buscarPorCpf("52998224725")).thenReturn(Optional.of(cliente));

        assertEquals(List.of(cliente), controller.listar());
        assertEquals(Optional.of(cliente), controller.buscarPorCpf("52998224725"));
    }
}
