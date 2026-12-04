package com.techlab.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * El carrito completo que manda el frontend (lo guarda en localStorage).
 * Ejemplo: { "items": [ { "productoId": 1, "cantidad": 2 }, { "productoId": 3, "cantidad": 1 } ] }
 */
public class CarritoRequest {

	// @NotEmpty: la lista no puede ser null ni estar vacía.
	// @Valid: valida también cada ítem (productoId y cantidad).
	// @NotNull dentro de la lista: rechaza ítems null, como [ null ].
	@NotEmpty(message = "El carrito está vacío")
	@Valid
	private List<@NotNull(message = "El ítem no puede ser null") ItemCarritoRequest> items;

	// Constructor vacío y setter: Jackson los usa para armar el objeto a partir del JSON
	public CarritoRequest() {
	}

	public CarritoRequest(List<ItemCarritoRequest> items) {
		this.items = items;
	}

	public List<ItemCarritoRequest> getItems() {
		return items;
	}

	public void setItems(List<ItemCarritoRequest> items) {
		this.items = items;
	}
}
