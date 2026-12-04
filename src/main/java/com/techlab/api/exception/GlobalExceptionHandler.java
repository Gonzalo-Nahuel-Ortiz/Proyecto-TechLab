package com.techlab.api.exception;

import com.techlab.api.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejo centralizado de errores: atrapa las excepciones que se lanzan en cualquier controller
 * y las convierte en una respuesta JSON (ErrorResponse) con el código HTTP que corresponde.
 * Así los controllers y services no tienen que armar respuestas de error a mano.
 */
@RestControllerAdvice // Aplica a todos los @RestController de la aplicación
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// 404: el cliente pidió un id que no existe
	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<ErrorResponse> manejarNoEncontrado(RecursoNoEncontradoException ex) {
		return responder(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	// 409: el pedido es válido, pero choca con datos que ya existen (nombre repetido)
	// o con el estado actual (borrar algo que está en uso)
	@ExceptionHandler({RecursoDuplicadoException.class, OperacionNoPermitidaException.class})
	public ResponseEntity<ErrorResponse> manejarConflicto(RuntimeException ex) {
		return responder(HttpStatus.CONFLICT, ex.getMessage());
	}

	// 400: el cliente pidió una cantidad que no se puede cumplir con el stock disponible
	@ExceptionHandler(StockInsuficienteException.class)
	public ResponseEntity<ErrorResponse> manejarStockInsuficiente(StockInsuficienteException ex) {
		return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	// 400: un dato pasó las anotaciones de validación pero igual es inválido (por ejemplo, categoría sin id)
	@ExceptionHandler(DatoInvalidoException.class)
	public ResponseEntity<ErrorResponse> manejarDatoInvalido(DatoInvalidoException ex) {
		return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	// 400: falló un @Valid (por ejemplo, @NotBlank o @Size). Se devuelve qué campo falló y por qué
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
		Map<String, String> errores = new LinkedHashMap<>();
		for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
			errores.putIfAbsent(fe.getField(), fe.getDefaultMessage()); // si un campo falla 2 veces, queda el primero
		}
		HttpStatus status = HttpStatus.BAD_REQUEST;
		ErrorResponse body = new ErrorResponse(status.value(), status.getReasonPhrase(),
				"Hay datos inválidos en la solicitud", errores);
		return ResponseEntity.status(status).body(body);
	}

	// 400: el JSON del cuerpo está mal escrito o un campo tiene un tipo incorrecto
	// (por ejemplo, "precio": "abc")
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> manejarJsonInvalido(HttpMessageNotReadableException ex) {
		return responder(HttpStatus.BAD_REQUEST,
				"El cuerpo de la solicitud no es un JSON válido o tiene un dato con un tipo incorrecto");
	}

	// 400: un parámetro de la URL tiene un tipo incorrecto (por ejemplo, GET /api/categorias/abc)
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> manejarParametroInvalido(MethodArgumentTypeMismatchException ex) {
		return responder(HttpStatus.BAD_REQUEST,
				"El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue());
	}

	// 409: MySQL rechazó el dato por una restricción (UNIQUE, clave foránea, etc.).
	// Cubre los casos que el service no detecta antes, como "Panaderia" vs "Panadería",
	// que MySQL considera iguales por la collation. El detalle técnico va al log, no al cliente.
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException ex) {
		log.warn("Violación de integridad de datos: {}", ex.getMostSpecificCause().getMessage());
		return responder(HttpStatus.CONFLICT, "El dato entra en conflicto con uno existente");
	}

	// 500: cualquier otro error inesperado. El detalle (stack trace) va al log y no se le muestra
	// al cliente, para no exponer información interna.
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> manejarGeneral(Exception ex) {
		// Los errores propios de Spring MVC (ruta inexistente = 404, método no soportado = 405, etc.)
		// ya traen su código correcto: se respeta en vez de convertirlos en 500.
		if (ex instanceof org.springframework.web.ErrorResponse springError) {
			HttpStatusCode status = springError.getStatusCode();
			HttpStatus httpStatus = HttpStatus.resolve(status.value());
			String error = httpStatus != null ? httpStatus.getReasonPhrase() : "Error";
			String mensaje = springError.getBody().getDetail();
			return ResponseEntity.status(status)
					.body(new ErrorResponse(status.value(), error, mensaje));
		}
		log.error("Error inesperado", ex);
		return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
	}

	// Arma la respuesta con el formato común
	private ResponseEntity<ErrorResponse> responder(HttpStatus status, String mensaje) {
		ErrorResponse body = new ErrorResponse(status.value(), status.getReasonPhrase(), mensaje);
		return ResponseEntity.status(status).body(body);
	}
}
