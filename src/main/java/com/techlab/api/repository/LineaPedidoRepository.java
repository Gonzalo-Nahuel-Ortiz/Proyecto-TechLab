package com.techlab.api.repository;

import com.techlab.api.model.LineaPedido;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla "lineas_pedido".
 */
public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Long> {

	// true si el producto figura en algún pedido. Sirve para no borrar productos ya vendidos.
	boolean existsByProductoId(Long productoId);
}
