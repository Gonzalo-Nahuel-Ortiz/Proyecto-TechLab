package com.techlab.api.dto;

import java.math.BigDecimal;

/**
 * Una línea del carrito o de un pedido, como se devuelve en el JSON.
 */
public class LineaResponse {

	private final Long productoId;
	private final String nombre;
	private final int cantidad;
	private final BigDecimal precioUnitario;
	private final BigDecimal subtotal;

	public LineaResponse(Long productoId, String nombre, int cantidad, BigDecimal precioUnitario,
			BigDecimal subtotal) {
		this.productoId = productoId;
		this.nombre = nombre;
		this.cantidad = cantidad;
		this.precioUnitario = precioUnitario;
		this.subtotal = subtotal;
	}

	public Long getProductoId() {
		return productoId;
	}

	public String getNombre() {
		return nombre;
	}

	public int getCantidad() {
		return cantidad;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}
}
