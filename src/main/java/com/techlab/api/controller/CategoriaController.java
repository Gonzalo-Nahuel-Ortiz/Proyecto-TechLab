package com.techlab.api.controller;

import com.techlab.api.model.Categoria;
import com.techlab.api.service.CategoriaService;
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
@Tag(name = "Categorías", description = "Alta, consulta, edición y baja de categorías")
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	// GET /api/categorias -> 200 con la lista (vacía si no hay ninguna)
	@Operation(summary = "Listar todas las categorías")
	@GetMapping
	public ResponseEntity<List<Categoria>> listar() {
		return ResponseEntity.ok(categoriaService.listar());
	}

	// GET /api/categorias/{id} -> 200 con la categoría, o 404 si no existe
	@Operation(summary = "Obtener una categoría por id")
	@ApiResponse(responseCode = "200", description = "La categoría pedida")
	@ApiResponse(responseCode = "400", description = "El id no es un número")
	@ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
	@GetMapping("/{id}")
	public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(categoriaService.obtenerPorId(id));
	}

	// POST /api/categorias -> 201 Created con la categoría creada.
	// @Valid aplica las validaciones de la entidad (@NotBlank, @Size); si fallan, responde 400.
	@Operation(summary = "Crear una categoría")
	@ApiResponse(responseCode = "201", description = "Categoría creada (header Location con su URL)")
	@ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal escrito")
	@ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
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
	@Operation(summary = "Actualizar una categoría")
	@ApiResponse(responseCode = "200", description = "Categoría actualizada")
	@ApiResponse(responseCode = "400", description = "Datos inválidos, JSON mal escrito o id que no es un número")
	@ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
	@ApiResponse(responseCode = "409", description = "Ya existe otra categoría con ese nombre")
	@PutMapping("/{id}")
	public ResponseEntity<Categoria> actualizar(@PathVariable Long id, @Valid @RequestBody Categoria datos) {
		return ResponseEntity.ok(categoriaService.actualizar(id, datos));
	}

	// DELETE /api/categorias/{id} -> 204 No Content (se borró y no hay nada para devolver)
	@Operation(summary = "Eliminar una categoría")
	@ApiResponse(responseCode = "204", description = "Categoría eliminada")
	@ApiResponse(responseCode = "400", description = "El id no es un número")
	@ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
	@ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
