package com.ordermanagermvc.model.entity;

import com.ordermanagermvc.model.entity.enums.FormaPagamento;
import com.ordermanagermvc.model.entity.enums.StatusPagamento;

import java.math.BigDecimal;
import java.util.Objects;

public class Pagamento {
    private final String uuId;
    private final Pedido pedido;
    private BigDecimal valor;
    private FormaPagamento formaPagamento;
    private StatusPagamento status;

    public Pagamento(String uuId, Pedido pedido, BigDecimal valor, FormaPagamento formaPagamento) {
        this.uuId = uuId;
        this.pedido = pedido;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.status = StatusPagamento.PENDENTE;
    }

    public String getUuId() {
        return uuId;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public void setStatus(StatusPagamento status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pagamento pagamento = (Pagamento) o;
        return Objects.equals(uuId, pagamento.uuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuId);
    }

    @Override
    public String toString() {
        return "Pagamento #" + uuId + " | Pedido: " + pedido.getUuId()
                + " | Valor: R$ " + valor + " | Forma: " + formaPagamento
                + " | Status: " + status;
    }
}
