package com.techlab.api.controller;

import com.techlab.api.model.Producto;
import com.techlab.api.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de productos. Solo recibe la petición, llama al service y arma la respuesta.
 * Los errores (404, 409, 400) no se atrapan acá: los resuelve el GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// GET /api/productos                -> todos
	// GET /api/productos?nombre=texto   -> búsqueda por nombre
	// GET /api/productos?categoriaId=1  -> productos de una categoría (404 si la categoría no existe)
	// Los dos parámetros son opcionales. Si vienen los dos, se usa el nombre.
	@GetMapping
	public ResponseEntity<List<Producto>> listar(@RequestParam(required = false) String nombre,
			@RequestParam(required = false) Long categoriaId) {
		if (nombre != null) {
			return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
		}
		if (categoriaId != null) {
			return ResponseEntity.ok(productoService.listarPorCategoria(categoriaId));
		}
		return ResponseEntity.ok(productoService.listar());
	}

	// GET /api/productos/{id} -> 200 con el producto, o 404 si no existe
	@GetMapping("/{id}")
	public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.obtenerPorId(id));
	}

	// POST /api/productos -> 201 Created con el producto creado.
	// @Valid aplica las validaciones de la entidad (@NotBlank, @Positive, etc.); si fallan, responde 400.
	@PostMapping
	public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
		Producto creado = productoService.crear(producto);
		// Header "Location" con la URL del nuevo producto, por ejemplo /api/productos/5
		URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(creado.getId())
				.toUri();
		return ResponseEntity.created(ubicacion).body(creado);
	}

	// PUT /api/productos/{id} -> 200 con el producto actualizado
	@PutMapping("/{id}")
	public ResponseEntity<Producto> actualizar(@PathVariable Long id, @Valid @RequestBody Producto datos) {
		return ResponseEntity.ok(productoService.actualizar(id, datos));
	}

	// DELETE /api/productos/{id} -> 204 No Content
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
