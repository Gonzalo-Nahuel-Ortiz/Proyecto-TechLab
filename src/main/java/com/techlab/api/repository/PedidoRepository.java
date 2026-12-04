package com.techlab.api.repository;

import com.techlab.api.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla "pedidos". Con lo que trae JpaRepository alcanza (save, findAll, findById).
 * Las líneas se guardan junto con el pedido gracias al cascade.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
