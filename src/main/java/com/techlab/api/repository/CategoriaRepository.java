package com.techlab.api.repository;

import com.techlab.api.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla "categorias".
 * Al extender JpaRepository ya tenemos save, findById, findAll, deleteById, etc. sin escribir SQL.
 * Spring crea la implementación automáticamente.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

	// Spring arma la consulta a partir del nombre del método.
	// true si ya existe una categoría con ese nombre (sin distinguir mayúsculas). Se usa al crear.
	boolean existsByNombreIgnoreCase(String nombre);

	// Igual que el anterior, pero ignora la categoría con ese id. Se usa al actualizar,
	// para que una categoría pueda conservar su propio nombre.
	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
