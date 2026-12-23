package com.ordermanagermvc;


import com.ordermanagermvc.controller.BonecoController;
import com.ordermanagermvc.controller.ClienteController;
import com.ordermanagermvc.controller.EnderecoController;
import com.ordermanagermvc.controller.PedidoController;
import com.ordermanagermvc.model.entity.Boneco;
import com.ordermanagermvc.view.ConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConsoleViewTest {

    @Mock
    private  PedidoController pedidoController;
    @Mock
    private  ClienteController clienteController;
    @Mock
    private  EnderecoController enderecoController;
    @Mock
    private  BonecoController bonecoController;

    private ConsoleView consoleView;

    @BeforeEach
    void setUp(){
        consoleView = new ConsoleView(pedidoController,clienteController,enderecoController,bonecoController);
    }

    @Test
    @DisplayName("Deve lançar NoSuchElementException quando a entrada for apenas vazia")
    void deveLancarNoSuchElementExceptionQuandoEntradaForApenasVazia(){
        InputStream inOriginal = System.in;

        try {
            String entradaInvalida = "\n";

            System.setIn(new ByteArrayInputStream(entradaInvalida.getBytes()));

            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            assertThrows(NoSuchElementException.class, () -> {
                consoleView.lerEntradaValidaString("Nome");
            });

        } finally {
            System.setIn(inOriginal);
        }

    }

    @Test
    @DisplayName("Deve retornar entrada quando ler corretamente")
    void deveRetornarEntradaQuandoLerCorretamente(){
        InputStream inOriginal = System.in;

        try {
            String entradaValida = "joao";

            System.setIn(new ByteArrayInputStream(entradaValida.getBytes()));

            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            String saida = consoleView.lerEntradaValidaString("Nome");
            assertEquals("joao", saida.trim());

        } finally {
            System.setIn(inOriginal);
        }

    }

    @Test
    void deveLerNumeroInteiroERetentarEntradaInvalida() {
        InputStream inOriginal = System.in;
        try {
            System.setIn(new ByteArrayInputStream("abc\n3\n".getBytes()));
            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            assertEquals(Integer.valueOf(3), consoleView.lerEntradaValidaNum("Quantidade"));
        } finally {
            System.setIn(inOriginal);
        }
    }

    @Test
    void deveSairDoMenuComOpcaoZero() {
        InputStream inOriginal = System.in;
        try {
            System.setIn(new ByteArrayInputStream("0\n".getBytes()));
            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            consoleView.exibirMenu();
        } finally {
            System.setIn(inOriginal);
        }
    }

    @Test
    void deveListarSomenteBonecosNoLimiteDeEstoqueInformado() {
        InputStream inOriginal = System.in;
        PrintStream outOriginal = System.out;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream("21\n5\n0\n".getBytes()));
            System.setOut(new PrintStream(saida));
            when(bonecoController.listarTodos()).thenReturn(List.of(
                    new Boneco("b1", "Estoque baixo", BigDecimal.TEN, "Ação", 5),
                    new Boneco("b2", "Estoque suficiente", BigDecimal.TEN, "Ação", 6)));
            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            consoleView.exibirMenu();

            assertTrue(saida.toString().contains("Estoque baixo"));
            assertFalse(saida.toString().contains("Estoque suficiente"));
        } finally {
            System.setIn(inOriginal);
            System.setOut(outOriginal);
        }
    }

    @Test
    void deveConsultarEstoqueDoBonecoPorId() {
        InputStream inOriginal = System.in;
        PrintStream outOriginal = System.out;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream("22\nb1\n0\n".getBytes()));
            System.setOut(new PrintStream(saida));
            when(bonecoController.quantidadeEstoque("b1")).thenReturn(Optional.of(7));
            consoleView = new ConsoleView(pedidoController, clienteController, enderecoController, bonecoController);

            consoleView.exibirMenu();

            assertTrue(saida.toString().contains("Estoque disponível: 7"));
        } finally {
            System.setIn(inOriginal);
            System.setOut(outOriginal);
        }
    }







}
