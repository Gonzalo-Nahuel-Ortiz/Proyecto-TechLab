package com.techlab.api.service;

import com.techlab.api.exception.OperacionNoPermitidaException;
import com.techlab.api.exception.RecursoDuplicadoException;
import com.techlab.api.exception.RecursoNoEncontradoException;
import com.techlab.api.model.Categoria;
import com.techlab.api.repository.CategoriaRepository;
import com.techlab.api.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de negocio de las categorías. El controller la usa y no habla directo con el repositorio.
 * Si algo no se puede hacer, lanza una excepción propia y el GlobalExceptionHandler arma la respuesta.
 */
@Service // Spring crea una sola instancia de esta clase y la inyecta donde se necesite
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;

	// Inyección por constructor: Spring pasa los repositorios automáticamente.
	// Se usa ProductoRepository (y no ProductoService) para no crear una dependencia circular,
	// porque ProductoService ya usa CategoriaService.
	public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
	}

	public List<Categoria> listar() {
		return categoriaRepository.findAll();
	}

	public Categoria obtenerPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id));
	}

	public Categoria crear(Categoria categoria) {
		categoria.setId(null); // Se ignora el id que venga en el JSON: lo genera la base
		String nombre = categoria.getNombre().trim();
		if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
			throw new RecursoDuplicadoException("Ya existe una categoría con el nombre '" + nombre + "'");
		}
		categoria.setNombre(nombre);
		return categoriaRepository.save(categoria);
	}

	public Categoria actualizar(Long id, Categoria datos) {
		Categoria existente = obtenerPorId(id); // Si no existe, lanza 404
		String nombre = datos.getNombre().trim();
		// Se busca el nombre en las OTRAS categorías, así una categoría puede conservar su propio nombre
		if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new RecursoDuplicadoException("Ya existe una categoría con el nombre '" + nombre + "'");
		}
		existente.setNombre(nombre);
		existente.setDescripcion(datos.getDescripcion());
		return categoriaRepository.save(existente);
	}

	public void eliminar(Long id) {
		Categoria existente = obtenerPorId(id); // Si no existe, lanza 404
		// No se puede borrar una categoría que todavía tiene productos -> 409
		if (productoRepository.existsByCategoriaId(id)) {
			throw new OperacionNoPermitidaException(
					"No se puede eliminar la categoría porque tiene productos asociados");
		}
		categoriaRepository.delete(existente);
	}
}
