package com.techlab.api.exception;

/**
 * Se lanza cuando la operación choca con el estado actual de los datos
 * (por ejemplo, borrar una categoría que todavía tiene productos).
 * El GlobalExceptionHandler la convierte en una respuesta 409 Conflict.
 */
public class OperacionNoPermitidaException extends RuntimeException {

	public OperacionNoPermitidaException(String mensaje) {
		super(mensaje);
	}
}
