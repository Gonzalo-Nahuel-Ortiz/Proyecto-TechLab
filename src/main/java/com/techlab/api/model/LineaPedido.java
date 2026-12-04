package com.techlab.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Una línea de un pedido: qué producto, cuántas unidades y a qué precio.
 * Guarda el precio del momento de la compra, así el pedido no cambia si después se actualiza el producto.
 */
@Entity
@Table(name = "lineas_pedido")
public class LineaPedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Muchas líneas pertenecen a un pedido (columna pedido_id, clave foránea a pedidos)
	@ManyToOne
	@JoinColumn(name = "pedido_id", nullable = false)
	private Pedido pedido;

	// Muchas líneas pueden ser del mismo producto (columna producto_id, clave foránea a productos)
	@ManyToOne
	@JoinColumn(name = "producto_id", nullable = false)
	private Producto producto;

	@Column(nullable = false)
	private Integer cantidad;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precioUnitario; // Precio del producto al momento de la compra

	// Constructor vacío: JPA lo necesita
	public LineaPedido() {
	}

	public LineaPedido(Producto producto, Integer cantidad, BigDecimal precioUnitario) {
		this.producto = producto;
		this.cantidad = cantidad;
		this.precioUnitario = precioUnitario;
	}

	// Subtotal = precio unitario * cantidad. Se calcula, no se guarda en la base.
	public BigDecimal getSubtotal() {
		return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Pedido getPedido() {
		return pedido;
	}

	public void setPedido(Pedido pedido) {
		this.pedido = pedido;
	}

	public Producto getProducto() {
		return producto;
	}

	public void setProducto(Producto producto) {
		this.producto = producto;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(BigDecimal precioUnitario) {
		this.precioUnitario = precioUnitario;
	}
}
