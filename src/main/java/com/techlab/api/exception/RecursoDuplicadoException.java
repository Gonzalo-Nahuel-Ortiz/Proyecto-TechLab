package com.techlab.api.exception;

/**
 * Se lanza cuando se intenta guardar un dato que ya existe (por ejemplo, una categoría con un nombre repetido).
 * El GlobalExceptionHandler la convierte en una respuesta 409 Conflict.
 */
public class RecursoDuplicadoException extends RuntimeException {

	public RecursoDuplicadoException(String mensaje) {
		super(mensaje);
	}
}
