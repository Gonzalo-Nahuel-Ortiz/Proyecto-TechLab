package com.techlab.api.service;

import com.techlab.api.dto.CarritoRequest;
import com.techlab.api.dto.CarritoResumenResponse;
import com.techlab.api.dto.ItemCarritoRequest;
import com.techlab.api.dto.LineaResponse;
import com.techlab.api.dto.PedidoResponse;
import com.techlab.api.exception.RecursoNoEncontradoException;
import com.techlab.api.exception.StockInsuficienteException;
import com.techlab.api.model.LineaPedido;
import com.techlab.api.model.Pedido;
import com.techlab.api.model.Producto;
import com.techlab.api.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica del carrito y de los pedidos. El carrito vive en el frontend (localStorage);
 * acá se valida, se calculan los totales y se confirma como Pedido.
 */
@Service
public class PedidoService {

	private final PedidoRepository pedidoRepository;
	private final ProductoService productoService;

	public PedidoService(PedidoRepository pedidoRepository, ProductoService productoService) {
		this.pedidoRepository = pedidoRepository;
		this.productoService = productoService;
	}

	// Valida el carrito y calcula los totales. NO guarda nada ni descuenta stock.
	@Transactional(readOnly = true)
	public CarritoResumenResponse resumirCarrito(CarritoRequest carrito) {
		List<LineaPedido> lineas = armarLineas(carrito);
		int cantidadTotal = 0;
		for (LineaPedido linea : lineas) {
			cantidadTotal += linea.getCantidad();
		}
		return new CarritoResumenResponse(aLineasResponse(lineas), cantidadTotal, calcularTotal(lineas));
	}

	// Confirma la compra: crea el pedido, descuenta el stock y guarda.
	// @Transactional: todo se hace en una sola transacción. Si algo falla, se deshace todo
	// y no queda stock descontado a medias.
	@Transactional
	public PedidoResponse confirmarPedido(CarritoRequest carrito) {
		// 1) Se valida TODO el carrito (productos y stock) antes de tocar nada
		List<LineaPedido> lineas = armarLineas(carrito);

		// 2) Recién ahora se arma el pedido y se descuenta el stock
		Pedido pedido = new Pedido(LocalDateTime.now());
		for (LineaPedido linea : lineas) {
			Producto producto = linea.getProducto();
			producto.setStock(producto.getStock() - linea.getCantidad());
			pedido.agregarLinea(linea);
		}
		pedido.setTotal(calcularTotal(lineas));

		// Al guardar el pedido se guardan sus líneas (cascade). Los productos se actualizan solos
		// al terminar la transacción, porque JPA detecta que cambió su stock.
		return aPedidoResponse(pedidoRepository.save(pedido));
	}

	@Transactional(readOnly = true)
	public List<PedidoResponse> listar() {
		List<PedidoResponse> respuesta = new ArrayList<>();
		for (Pedido pedido : pedidoRepository.findAll()) {
			respuesta.add(aPedidoResponse(pedido));
		}
		return respuesta;
	}

	@Transactional(readOnly = true)
	public PedidoResponse obtenerPorId(Long id) {
		Pedido pedido = pedidoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con id " + id));
		return aPedidoResponse(pedido);
	}

	// Convierte el carrito en líneas validadas:
	// - suma las cantidades de un mismo producto que aparece repetido
	// - busca cada producto (404 si no existe)
	// - verifica el stock (400 si no alcanza)
	// - guarda el precio del momento en cada línea
	private List<LineaPedido> armarLineas(CarritoRequest carrito) {
		// LinkedHashMap mantiene el orden en que llegaron los productos.
		// Se suma en long para que cantidades enormes no se pasen del máximo de un int.
		Map<Long, Long> cantidades = new LinkedHashMap<>();
		for (ItemCarritoRequest item : carrito.getItems()) {
			cantidades.merge(item.getProductoId(), item.getCantidad().longValue(), Long::sum);
		}

		List<LineaPedido> lineas = new ArrayList<>();
		for (Map.Entry<Long, Long> entrada : cantidades.entrySet()) {
			Producto producto = productoService.obtenerPorId(entrada.getKey()); // 404 si no existe
			long solicitado = entrada.getValue();
			if (solicitado > producto.getStock()) {
				throw new StockInsuficienteException("Stock insuficiente para '" + producto.getNombre()
						+ "'. Disponible: " + producto.getStock() + ", solicitado: " + solicitado);
			}
			// Si pasó el control, la cantidad es como mucho el stock, así que entra en un int
			lineas.add(new LineaPedido(producto, (int) solicitado, producto.getPrecio()));
		}
		return lineas;
	}

	// Total = suma de los subtotales de cada línea
	private BigDecimal calcularTotal(List<LineaPedido> lineas) {
		BigDecimal total = BigDecimal.ZERO;
		for (LineaPedido linea : lineas) {
			total = total.add(linea.getSubtotal());
		}
		return total;
	}

	private List<LineaResponse> aLineasResponse(List<LineaPedido> lineas) {
		List<LineaResponse> respuesta = new ArrayList<>();
		for (LineaPedido linea : lineas) {
			respuesta.add(new LineaResponse(linea.getProducto().getId(), linea.getProducto().getNombre(),
					linea.getCantidad(), linea.getPrecioUnitario(), linea.getSubtotal()));
		}
		return respuesta;
	}

	private PedidoResponse aPedidoResponse(Pedido pedido) {
		return new PedidoResponse(pedido.getId(), pedido.getFecha(), aLineasResponse(pedido.getLineas()),
				pedido.getTotal());
	}
}
