package com.techlab.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Producto que se vende en el ecommerce.
 * El tipo de producto (bebida, comida, etc.) se indica con su Categoria.
 */
@Entity // Esta clase se guarda como una tabla en la base de datos
@Table(name = "productos") // Nombre de la tabla en MySQL
public class Producto {

	@Id // Clave primaria
	@GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL genera el id solo (AUTO_INCREMENT)
	private Long id;

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
	@Column(nullable = false, unique = true, length = 100) // NOT NULL, UNIQUE y VARCHAR(100)
	private String nombre;

	@Size(max = 500, message = "La descripción no puede superar los 500 caracteres") // Opcional
	@Column(length = 500)
	private String descripcion;

	// BigDecimal evita los errores de redondeo de double al trabajar con dinero
	@NotNull(message = "El precio es obligatorio")
	@Positive(message = "El precio debe ser mayor a 0")
	@Column(nullable = false, precision = 10, scale = 2) // DECIMAL(10,2): hasta 99999999.99
	private BigDecimal precio;

	@NotNull(message = "El stock es obligatorio")
	@PositiveOrZero(message = "El stock no puede ser negativo")
	@Column(nullable = false)
	private Integer stock;

	@Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres") // Opcional, la usa el frontend
	@Column(length = 500)
	private String imagenUrl;

	// Muchos productos pertenecen a una categoría.
	// En la tabla se guarda la columna categoria_id, que es clave foránea a categorias.
	// Sin @Valid: el cliente manda solo { "categoria": { "id": 1 } } y no hay que validar el nombre.
	@NotNull(message = "La categoría es obligatoria")
	@ManyToOne // Por defecto es EAGER: la categoría se carga junto con el producto
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	// Constructor vacío: JPA lo necesita para crear los objetos al leer de la base
	public Producto() {
	}

	public Producto(String nombre, String descripcion, BigDecimal precio, Integer stock,
			String imagenUrl, Categoria categoria) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.precio = precio;
		this.stock = stock;
		this.imagenUrl = imagenUrl;
		this.categoria = categoria;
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

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getImagenUrl() {
		return imagenUrl;
	}

	public void setImagenUrl(String imagenUrl) {
		this.imagenUrl = imagenUrl;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}
}
