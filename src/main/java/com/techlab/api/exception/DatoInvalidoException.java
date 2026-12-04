package com.techlab.api.exception;

/**
 * Se lanza cuando un dato pasa las anotaciones de validación (@NotNull, @Size, etc.)
 * pero igual es inválido (por ejemplo, una categoría que llega sin id).
 * El GlobalExceptionHandler la convierte en una respuesta 400 Bad Request.
 */
public class DatoInvalidoException extends RuntimeException {

	public DatoInvalidoException(String mensaje) {
		super(mensaje);
	}
}
