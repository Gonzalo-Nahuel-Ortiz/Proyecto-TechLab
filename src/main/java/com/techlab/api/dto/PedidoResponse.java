package com.techlab.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Un pedido confirmado, como se devuelve en el JSON.
 * Se usa en vez de la entidad Pedido para no exponerla y evitar la referencia circular
 * Pedido -> LineaPedido -> Pedido al convertir a JSON.
 */
public class PedidoResponse {

	private final Long id;
	private final LocalDateTime fecha;
	private final List<LineaResponse> lineas;
	private final BigDecimal total;

	public PedidoResponse(Long id, LocalDateTime fecha, List<LineaResponse> lineas, BigDecimal total) {
		this.id = id;
		this.fecha = fecha;
		this.lineas = lineas;
		this.total = total;
	}

	public Long getId() {
		return id;
	}

	public LocalDateTime getFecha() {
		return fecha;
	}

	public List<LineaResponse> getLineas() {
		return lineas;
	}

	public BigDecimal getTotal() {
		return total;
	}
}
