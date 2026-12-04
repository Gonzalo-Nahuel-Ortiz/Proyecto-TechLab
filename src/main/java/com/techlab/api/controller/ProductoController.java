package com.techlab.api.controller;

import com.techlab.api.model.Producto;
import com.techlab.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Productos", description = "Catálogo: alta, consulta, búsqueda, edición y baja de productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// GET /api/productos                -> todos
	// GET /api/productos?nombre=texto   -> búsqueda por nombre
	// GET /api/productos?categoriaId=1  -> productos de una categoría (404 si la categoría no existe)
	// Los dos parámetros son opcionales. Si vienen los dos, se usa el nombre.
	@Operation(summary = "Listar productos, con filtro opcional por nombre o por categoría")
	@ApiResponse(responseCode = "200", description = "Lista de productos (vacía si no hay)")
	@ApiResponse(responseCode = "400", description = "El categoriaId no es un número")
	@ApiResponse(responseCode = "404", description = "No existe la categoría indicada en categoriaId")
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
	@Operation(summary = "Obtener un producto por id")
	@ApiResponse(responseCode = "200", description = "El producto pedido")
	@ApiResponse(responseCode = "400", description = "El id no es un número")
	@ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
	@GetMapping("/{id}")
	public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.obtenerPorId(id));
	}

	// POST /api/productos -> 201 Created con el producto creado.
	// @Valid aplica las validaciones de la entidad (@NotBlank, @Positive, etc.); si fallan, responde 400.
	@Operation(summary = "Crear un producto (la categoría se indica como { \"id\": 1 })")
	@ApiResponse(responseCode = "201", description = "Producto creado (header Location con su URL)")
	@ApiResponse(responseCode = "400", description = "Datos inválidos, categoría sin id o JSON mal escrito")
	@ApiResponse(responseCode = "404", description = "No existe la categoría indicada")
	@ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre")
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
	@Operation(summary = "Actualizar un producto")
	@ApiResponse(responseCode = "200", description = "Producto actualizado")
	@ApiResponse(responseCode = "400", description = "Datos inválidos, categoría sin id, JSON mal escrito o id que no es un número")
	@ApiResponse(responseCode = "404", description = "No existe el producto o la categoría indicada")
	@ApiResponse(responseCode = "409", description = "Ya existe otro producto con ese nombre")
	@PutMapping("/{id}")
	public ResponseEntity<Producto> actualizar(@PathVariable Long id, @Valid @RequestBody Producto datos) {
		return ResponseEntity.ok(productoService.actualizar(id, datos));
	}

	// DELETE /api/productos/{id} -> 204 No Content
	@Operation(summary = "Eliminar un producto")
	@ApiResponse(responseCode = "204", description = "Producto eliminado")
	@ApiResponse(responseCode = "400", description = "El id no es un número")
	@ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
	@ApiResponse(responseCode = "409", description = "El producto figura en pedidos")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
