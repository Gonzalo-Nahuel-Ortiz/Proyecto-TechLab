package com.techlab.api.exception;

/**
 * Se lanza cuando se busca algo por id y no existe (por ejemplo, GET /api/categorias/99).
 * El GlobalExceptionHandler la convierte en una respuesta 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {

	public RecursoNoEncontradoException(String mensaje) {
		super(mensaje);
	}
}
