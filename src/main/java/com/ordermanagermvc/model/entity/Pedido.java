package com.ordermanagermvc.model.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import com.ordermanagermvc.model.entity.enums.StatusPedido;

public class Pedido {
	private final String uuId;
	private final Cliente cliente;
	private List<ItemPedido> items = new ArrayList<>();
	private List<Pagamento> pagamentos = new ArrayList<>();
	private StatusPedido status = StatusPedido.PENDENTE;


	public Pedido(String uuId, Cliente cliente) {
		this.uuId = uuId;
		this.cliente = cliente;
	}

	public String getUuId() { return uuId; }
	public Cliente getCliente() { return cliente; }
	public List<ItemPedido> getItems() { return Collections.unmodifiableList(items); }
	public List<Pagamento> getPagamentos() { return Collections.unmodifiableList(pagamentos); }
	public StatusPedido getStatus() { return status; }

	public void setStatus(StatusPedido status) {
		this.status = Objects.requireNonNull(status, "O status do pedido não pode ser nulo.");
	}

	public void adicionarItem(ItemPedido item){
		items.add(item);
	}

	public void adicionarPagamento(Pagamento pagamento) {
		pagamentos.add(Objects.requireNonNull(pagamento, "O pagamento não pode ser nulo."));
	}

	public BigDecimal valorTotal(){
		BigDecimal precoTotal = BigDecimal.ZERO;
		for (ItemPedido item: items){
			precoTotal = precoTotal.add(item.subtotal());

		}
		return  precoTotal;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Pedido pedido = (Pedido) o;
		return Objects.equals(uuId, pedido.uuId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uuId);
	}


	@Override
	public String toString() {
		return "Pedido #" + uuId + " | Cliente: " + cliente.getNome() +
				" | Qtd Itens: " + items.size() + " | Total: R$ " + valorTotal() +
				" | Status: " + status;
	}
}