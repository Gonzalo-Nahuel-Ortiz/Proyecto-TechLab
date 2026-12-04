package com.techlab.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Un ítem del carrito que manda el frontend: qué producto y cuántas unidades.
 * Ejemplo: { "productoId": 1, "cantidad": 2 }
 */
public class ItemCarritoRequest {

	@NotNull(message = "El id del producto es obligatorio")
	private Long productoId;

	@NotNull(message = "La cantidad es obligatoria")
	@Positive(message = "La cantidad debe ser mayor a 0")
	private Integer cantidad;

	// Constructor vacío y setters: Jackson los usa para armar el objeto a partir del JSON
	public ItemCarritoRequest() {
	}

	public ItemCarritoRequest(Long productoId, Integer cantidad) {
		this.productoId = productoId;
		this.cantidad = cantidad;
	}

	public Long getProductoId() {
		return productoId;
	}

	public void setProductoId(Long productoId) {
		this.productoId = productoId;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}
}
