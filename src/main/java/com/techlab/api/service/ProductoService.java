package com.techlab.api.service;

import com.techlab.api.exception.DatoInvalidoException;
import com.techlab.api.exception.OperacionNoPermitidaException;
import com.techlab.api.exception.RecursoDuplicadoException;
import com.techlab.api.exception.RecursoNoEncontradoException;
import com.techlab.api.model.Categoria;
import com.techlab.api.model.Producto;
import com.techlab.api.repository.LineaPedidoRepository;
import com.techlab.api.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de negocio de los productos. El controller la usa y no habla directo con el repositorio.
 * Si algo no se puede hacer, lanza una excepción propia y el GlobalExceptionHandler arma la respuesta.
 */
@Service
public class ProductoService {

	private final ProductoRepository productoRepository;
	private final CategoriaService categoriaService;
	private final LineaPedidoRepository lineaPedidoRepository;

	// Inyección por constructor: Spring pasa los repositorios y el service de categorías.
	// Se usa LineaPedidoRepository (y no PedidoService) para no crear una dependencia circular,
	// porque PedidoService ya usa ProductoService.
	public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService,
			LineaPedidoRepository lineaPedidoRepository) {
		this.productoRepository = productoRepository;
		this.categoriaService = categoriaService;
		this.lineaPedidoRepository = lineaPedidoRepository;
	}

	public List<Producto> listar() {
		return productoRepository.findAll();
	}

	public Producto obtenerPorId(Long id) {
		return productoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
	}

	// Productos cuyo nombre contiene el texto (sin distinguir mayúsculas)
	public List<Producto> buscarPorNombre(String texto) {
		return productoRepository.findByNombreContainingIgnoreCase(texto.trim());
	}

	public List<Producto> listarPorCategoria(Long categoriaId) {
		categoriaService.obtenerPorId(categoriaId); // Si la categoría no existe, lanza 404
		return productoRepository.findByCategoriaId(categoriaId);
	}

	public Producto crear(Producto producto) {
		producto.setId(null); // Se ignora el id que venga en el JSON: lo genera la base
		String nombre = producto.getNombre().trim();
		if (productoRepository.existsByNombreIgnoreCase(nombre)) {
			throw new RecursoDuplicadoException("Ya existe un producto con el nombre '" + nombre + "'");
		}
		producto.setNombre(nombre);
		// El JSON trae solo { "id": 1 }: se reemplaza por la categoría real de la base (404 si no existe)
		producto.setCategoria(buscarCategoria(producto.getCategoria()));
		return productoRepository.save(producto);
	}

	public Producto actualizar(Long id, Producto datos) {
		Producto existente = obtenerPorId(id); // Si no existe, lanza 404
		String nombre = datos.getNombre().trim();
		// Se busca el nombre en los OTROS productos, así un producto puede conservar su propio nombre
		if (productoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new RecursoDuplicadoException("Ya existe un producto con el nombre '" + nombre + "'");
		}
		existente.setNombre(nombre);
		existente.setDescripcion(datos.getDescripcion());
		existente.setPrecio(datos.getPrecio());
		existente.setStock(datos.getStock());
		existente.setImagenUrl(datos.getImagenUrl());
		existente.setCategoria(buscarCategoria(datos.getCategoria()));
		return productoRepository.save(existente);
	}

	public void eliminar(Long id) {
		Producto existente = obtenerPorId(id); // Si no existe, lanza 404
		// No se puede borrar un producto que figura en algún pedido -> 409
		if (lineaPedidoRepository.existsByProductoId(id)) {
			throw new OperacionNoPermitidaException("No se puede eliminar el producto porque figura en pedidos");
		}
		productoRepository.delete(existente);
	}

	// Trae de la base la categoría indicada en el JSON (solo viene su id)
	private Categoria buscarCategoria(Categoria categoria) {
		// "categoria": {} pasa el @NotNull, pero sin id no se puede buscar -> 400
		if (categoria == null || categoria.getId() == null) {
			throw new DatoInvalidoException("La categoría debe indicar su id");
		}
		return categoriaService.obtenerPorId(categoria.getId());
	}
}
