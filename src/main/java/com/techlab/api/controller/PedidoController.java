package com.techlab.api.controller;

import com.techlab.api.dto.CarritoRequest;
import com.techlab.api.dto.PedidoResponse;
import com.techlab.api.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de pedidos. Un pedido se crea confirmando el carrito.
 * No hay PUT ni DELETE: un pedido confirmado no se modifica.
 */
@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Confirmación de compras y consulta de pedidos")
public class PedidoController {

	private final PedidoService pedidoService;

	public PedidoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	// POST /api/pedidos -> 201 Created con el pedido. Descuenta el stock.
	@Operation(summary = "Confirmar el carrito como pedido (descuenta el stock)")
	@ApiResponse(responseCode = "201", description = "Pedido creado (header Location con su URL)")
	@ApiResponse(responseCode = "400", description = "Carrito vacío, cantidad inválida, stock insuficiente o JSON mal escrito")
	@ApiResponse(responseCode = "404", description = "Algún producto del carrito no existe")
	@PostMapping
	public ResponseEntity<PedidoResponse> confirmar(@Valid @RequestBody CarritoRequest carrito) {
		PedidoResponse pedido = pedidoService.confirmarPedido(carrito);
		// Header "Location" con la URL del nuevo pedido, por ejemplo /api/pedidos/5
		URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(pedido.getId())
				.toUri();
		return ResponseEntity.created(ubicacion).body(pedido);
	}

	// GET /api/pedidos -> 200 con la lista de pedidos
	@Operation(summary = "Listar todos los pedidos")
	@GetMapping
	public ResponseEntity<List<PedidoResponse>> listar() {
		return ResponseEntity.ok(pedidoService.listar());
	}

	// GET /api/pedidos/{id} -> 200 con el pedido, o 404 si no existe
	@Operation(summary = "Obtener un pedido por id")
	@ApiResponse(responseCode = "200", description = "El pedido buscado")
	@ApiResponse(responseCode = "400", description = "El id no es un número")
	@ApiResponse(responseCode = "404", description = "No existe un pedido con ese id")
	@GetMapping("/{id}")
	public ResponseEntity<PedidoResponse> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(pedidoService.obtenerPorId(id));
	}
}
