package com.ordermanagermvc;

import com.ordermanagermvc.business.impl.PedidoProcessor;
import com.ordermanagermvc.util.Logger;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoProcessorAndLoggerTest {
    @Test
    void pedidoProcessorDeveEncerrarQuandoThreadForInterrompida() {
        PedidoProcessor processor = new PedidoProcessor("Lote teste");
        Thread thread = new Thread(processor);
        thread.start();
        thread.interrupt();

        try {
            thread.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(!thread.isAlive());
        assertTrue(thread.isInterrupted());
    }

    @Test
    void loggerDeveEscreverInformacaoAvisoEErro() throws IOException {
        Logger logger = Logger.getInstance();
        Path log = Path.of("logs", LocalDate.now().toString() + ".log");
        byte[] conteudoOriginal = Files.exists(log) ? Files.readAllBytes(log) : null;

        try {
            logger.info("teste informativo");
            logger.warning("teste de aviso");
            logger.error("teste de erro", new IllegalStateException("falha"));

            assertTrue(Files.exists(log));
            String conteudo = Files.readString(log);
            assertTrue(conteudo.contains("INFO"));
            assertTrue(conteudo.contains("WARNING"));
            assertTrue(conteudo.contains("ERROR"));
        } finally {
            if (conteudoOriginal == null) {
                Files.deleteIfExists(log);
            } else {
                Files.write(log, conteudoOriginal);
            }
        }
    }
}
