package com.techlab.api.exception;

/**
 * Se lanza cuando se piden más unidades de un producto de las que hay en stock.
 * El GlobalExceptionHandler la convierte en una respuesta 400 Bad Request.
 */
public class StockInsuficienteException extends RuntimeException {

	public StockInsuficienteException(String mensaje) {
		super(mensaje);
	}
}
