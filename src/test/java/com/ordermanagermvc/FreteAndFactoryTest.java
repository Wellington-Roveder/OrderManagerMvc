package com.ordermanagermvc;

import com.ordermanagermvc.business.frete.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FreteAndFactoryTest {
    @Test
    void deveCriarEstrategiasCorretas() {
        assertInstanceOf(FreteSedex.class, TaxaFreteFactory.criarTaxaFrete(TiposFrete.SEDEX));
        assertInstanceOf(FretePac.class, TaxaFreteFactory.criarTaxaFrete(TiposFrete.PAC));
        assertInstanceOf(FreteRetiradaLocal.class,
                TaxaFreteFactory.criarTaxaFrete(TiposFrete.RETIRADA_LOCAL));
    }

    @Test
    void deveRejeitarTipoNulo() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> TaxaFreteFactory.criarTaxaFrete(null));
        assertEquals("Tipo de Frete não pode ser nulo.", erro.getMessage());
    }

    @Test
    void deveCalcularSedexComPeso() {
        FreteSedex frete = new FreteSedex();
        frete.calcularTaxa(new BigDecimal("2"));
        assertEquals(new BigDecimal("23.90"), frete.getValorTotal());
    }

    @Test
    void deveUsarTaxaFixaSedexSemPesoValido() {
        FreteSedex frete = new FreteSedex();
        frete.calcularTaxa(null);
        assertEquals(new BigDecimal("15.50"), frete.getValorTotal());
        frete.calcularTaxa(BigDecimal.ZERO);
        assertEquals(new BigDecimal("15.50"), frete.getValorTotal());
    }

    @Test
    void deveCalcularPacComPeso() {
        FretePac frete = new FretePac();
        frete.calcularTaxa(new BigDecimal("2"));
        assertEquals(new BigDecimal("26.40"), frete.getValorTotal());
    }

    @Test
    void deveUsarTaxaFixaPacSemPesoValido() {
        FretePac frete = new FretePac();
        frete.calcularTaxa(BigDecimal.ZERO);
        assertEquals(new BigDecimal("18.00"), frete.getValorTotal());
        frete.calcularTaxa(null);
        assertEquals(new BigDecimal("18.00"), frete.getValorTotal());
    }

    @Test
    void devePermitirCalculoDeRetiradaLocal() {
        FreteRetiradaLocal frete = new FreteRetiradaLocal();
        assertDoesNotThrow(() -> frete.calcularTaxa(new BigDecimal("10")));
    }
}
