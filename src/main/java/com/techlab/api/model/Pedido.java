package com.techlab.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido confirmado: agrupa varias líneas (producto + cantidad + precio del momento).
 * No se expone directo en el JSON: el controller devuelve un PedidoResponse.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDateTime fecha; // Fecha y hora en que se confirmó

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal total;

	// Un pedido tiene muchas líneas. "mappedBy" indica que la clave foránea está en LineaPedido.pedido.
	// cascade = ALL: al guardar el pedido se guardan sus líneas.
	// orphanRemoval = true: si se quita una línea de la lista, se borra de la base.
	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<LineaPedido> lineas = new ArrayList<>();

	// Constructor vacío: JPA lo necesita
	public Pedido() {
	}

	public Pedido(LocalDateTime fecha) {
		this.fecha = fecha;
	}

	// Agrega una línea y le asigna este pedido, para que las dos puntas de la relación queden enlazadas
	public void agregarLinea(LineaPedido linea) {
		linea.setPedido(this);
		lineas.add(linea);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getFecha() {
		return fecha;
	}

	public void setFecha(LocalDateTime fecha) {
		this.fecha = fecha;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public List<LineaPedido> getLineas() {
		return lineas;
	}

	public void setLineas(List<LineaPedido> lineas) {
		this.lineas = lineas;
	}
}
