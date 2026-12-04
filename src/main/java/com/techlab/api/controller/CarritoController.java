package com.techlab.api.controller;

import com.techlab.api.dto.CarritoRequest;
import com.techlab.api.dto.CarritoResumenResponse;
import com.techlab.api.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * El carrito se guarda en el frontend. Este endpoint lo valida y calcula los totales
 * para mostrarlos antes de comprar, sin guardar nada.
 */
@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Validación y totales del carrito, sin guardar nada")
public class CarritoController {

	private final PedidoService pedidoService;

	public CarritoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	// POST /api/carrito/resumen -> 200 con las líneas, unidades y total.
	// Es POST porque recibe el carrito en el cuerpo, aunque no crea nada.
	@Operation(summary = "Validar el carrito y calcular los totales (no descuenta stock)")
	@ApiResponse(responseCode = "200", description = "Líneas, unidades y total del carrito")
	@ApiResponse(responseCode = "400", description = "Carrito vacío, cantidad inválida, stock insuficiente o JSON mal escrito")
	@ApiResponse(responseCode = "404", description = "Algún producto del carrito no existe")
	@PostMapping("/resumen")
	public ResponseEntity<CarritoResumenResponse> resumir(@Valid @RequestBody CarritoRequest carrito) {
		return ResponseEntity.ok(pedidoService.resumirCarrito(carrito));
	}
}
