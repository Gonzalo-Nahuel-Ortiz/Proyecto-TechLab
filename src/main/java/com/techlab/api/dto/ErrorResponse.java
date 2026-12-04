package com.techlab.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuerpo JSON que devuelven todos los errores de la API, para que el frontend
 * siempre reciba el mismo formato.
 */
@JsonInclude(JsonInclude.Include.NON_NULL) // Los campos en null (como "errores") no aparecen en el JSON
@JsonPropertyOrder({"timestamp", "status", "error", "mensaje", "errores"}) // Orden fijo de los campos en el JSON
public class ErrorResponse {

	private final LocalDateTime timestamp;
	private final int status;
	private final String error;
	private final String mensaje;
	private final Map<String, String> errores; // campo -> mensaje; solo en errores de validación

	// Para la mayoría de los errores: sin detalle por campo
	public ErrorResponse(int status, String error, String mensaje) {
		this(status, error, mensaje, null);
	}

	// Para errores de validación (@Valid): incluye el detalle de cada campo
	public ErrorResponse(int status, String error, String mensaje, Map<String, String> errores) {
		this.timestamp = LocalDateTime.now();
		this.status = status;
		this.error = error;
		this.mensaje = mensaje;
		this.errores = errores;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public int getStatus() {
		return status;
	}

	public String getError() {
		return error;
	}

	public String getMensaje() {
		return mensaje;
	}

	public Map<String, String> getErrores() {
		return errores;
	}
}
