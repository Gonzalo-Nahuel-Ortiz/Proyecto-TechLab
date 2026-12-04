package com.techlab.api.repository;

import com.techlab.api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a la tabla "productos".
 * JpaRepository ya trae save, findById, findAll, deleteById, etc.
 * Los métodos de abajo los implementa Spring a partir de su nombre.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

	// true si ya existe un producto con ese nombre (sin distinguir mayúsculas). Se usa al crear.
	boolean existsByNombreIgnoreCase(String nombre);

	// Igual, pero ignorando el producto con ese id. Se usa al actualizar.
	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

	// true si la categoría tiene productos. Sirve para no borrar categorías en uso.
	boolean existsByCategoriaId(Long categoriaId);

	// Todos los productos de una categoría.
	List<Producto> findByCategoriaId(Long categoriaId);

	// Productos cuyo nombre contiene el texto buscado (sin distinguir mayúsculas).
	List<Producto> findByNombreContainingIgnoreCase(String texto);
}
