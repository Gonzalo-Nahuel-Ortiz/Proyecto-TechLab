package com.techlab.api.controller;

import com.techlab.api.dto.CarritoRequest;
import com.techlab.api.dto.PedidoResponse;
import com.techlab.api.service.PedidoService;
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
public class PedidoController {

	private final PedidoService pedidoService;

	public PedidoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	// POST /api/pedidos -> 201 Created con el pedido. Descuenta el stock.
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
	@GetMapping
	public ResponseEntity<List<PedidoResponse>> listar() {
		return ResponseEntity.ok(pedidoService.listar());
	}

	// GET /api/pedidos/{id} -> 200 con el pedido, o 404 si no existe
	@GetMapping("/{id}")
	public ResponseEntity<PedidoResponse> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(pedidoService.obtenerPorId(id));
	}
}
