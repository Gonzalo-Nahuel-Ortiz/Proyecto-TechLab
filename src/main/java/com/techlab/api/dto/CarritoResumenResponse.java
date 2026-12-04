package com.techlab.api.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen del carrito ya validado: líneas (con los repetidos sumados), unidades y total.
 * El frontend lo muestra antes de confirmar la compra.
 */
public class CarritoResumenResponse {

	private final List<LineaResponse> lineas;
	private final int cantidadTotal; // Total de unidades de todas las líneas
	private final BigDecimal total;

	public CarritoResumenResponse(List<LineaResponse> lineas, int cantidadTotal, BigDecimal total) {
		this.lineas = lineas;
		this.cantidadTotal = cantidadTotal;
		this.total = total;
	}

	public List<LineaResponse> getLineas() {
		return lineas;
	}

	public int getCantidadTotal() {
		return cantidadTotal;
	}

	public BigDecimal getTotal() {
		return total;
	}
}
