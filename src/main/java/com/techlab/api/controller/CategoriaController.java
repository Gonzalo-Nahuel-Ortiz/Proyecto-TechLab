package com.techlab.api.controller;

import com.techlab.api.model.Categoria;
import com.techlab.api.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de categorías. Solo recibe la petición, llama al service y arma la respuesta.
 * Los errores (404, 409, 400) no se atrapan acá: los resuelve el GlobalExceptionHandler.
 */
@RestController // Los métodos devuelven datos (JSON), no páginas HTML
@RequestMapping("/api/categorias") // Ruta base de todos los endpoints de esta clase
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	// GET /api/categorias -> 200 con la lista (vacía si no hay ninguna)
	@GetMapping
	public ResponseEntity<List<Categoria>> listar() {
		return ResponseEntity.ok(categoriaService.listar());
	}

	// GET /api/categorias/{id} -> 200 con la categoría, o 404 si no existe
	@GetMapping("/{id}")
	public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(categoriaService.obtenerPorId(id));
	}

	// POST /api/categorias -> 201 Created con la categoría creada.
	// @Valid aplica las validaciones de la entidad (@NotBlank, @Size); si fallan, responde 400.
	@PostMapping
	public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
		Categoria creada = categoriaService.crear(categoria);
		// Header "Location" con la URL de la nueva categoría, por ejemplo /api/categorias/5
		URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(creada.getId())
				.toUri();
		return ResponseEntity.created(ubicacion).body(creada);
	}

	// PUT /api/categorias/{id} -> 200 con la categoría actualizada
	@PutMapping("/{id}")
	public ResponseEntity<Categoria> actualizar(@PathVariable Long id, @Valid @RequestBody Categoria datos) {
		return ResponseEntity.ok(categoriaService.actualizar(id, datos));
	}

	// DELETE /api/categorias/{id} -> 204 No Content (se borró y no hay nada para devolver)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
