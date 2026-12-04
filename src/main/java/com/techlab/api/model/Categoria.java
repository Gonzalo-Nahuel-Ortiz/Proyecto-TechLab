package com.techlab.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Categoría de productos del ecommerce (por ejemplo: "Bebidas", "Panadería").
 */
@Entity // Le indica a JPA que esta clase se guarda como una tabla en la base de datos
@Table(name = "categorias") // Nombre de la tabla en MySQL
public class Categoria {

	@Id // Clave primaria de la tabla
	@GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL genera el id solo (AUTO_INCREMENT)
	private Long id;

	@NotBlank(message = "El nombre es obligatorio") // No puede ser null, vacío ni solo espacios
	@Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
	@Column(nullable = false, unique = true, length = 50) // En la tabla: NOT NULL, UNIQUE y VARCHAR(50)
	private String nombre;

	@Size(max = 255, message = "La descripción no puede superar los 255 caracteres") // Opcional, pero con largo máximo
	@Column(length = 255)
	private String descripcion;

	// Constructor vacío: JPA lo necesita para crear los objetos al leer de la base
	public Categoria() {
	}

	public Categoria(String nombre, String descripcion) {
		this.nombre = nombre;
		this.descripcion = descripcion;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
}
