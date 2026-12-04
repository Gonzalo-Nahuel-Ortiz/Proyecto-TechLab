// Carrito de compras guardado en el navegador (localStorage).
// Se guarda SOLO productoId y cantidad: el precio y el stock los da siempre la API,
// así nunca quedan desactualizados.

const CLAVE_CARRITO = "techlab-carrito";

// Devuelve el carrito como una lista de { productoId, cantidad }
function leerCarrito() {
  try {
    const datos = JSON.parse(localStorage.getItem(CLAVE_CARRITO));
    if (!Array.isArray(datos)) {
      return [];
    }
    // Se descartan ítems mal formados (por ejemplo, si alguien editó el localStorage a mano)
    return datos.filter((item) =>
      item && Number.isInteger(item.productoId) && Number.isInteger(item.cantidad) && item.cantidad > 0);
  } catch (error) {
    return []; // Si el JSON guardado está roto, se empieza con un carrito vacío
  }
}

function guardarCarrito(items) {
  localStorage.setItem(CLAVE_CARRITO, JSON.stringify(items));
}

// Cuántas unidades de un producto hay en el carrito (0 si no está)
function cantidadEnCarrito(productoId) {
  const item = leerCarrito().find((i) => i.productoId === productoId);
  return item ? item.cantidad : 0;
}

// Total de unidades del carrito (para el contador del encabezado)
function unidadesEnCarrito() {
  return leerCarrito().reduce((suma, item) => suma + item.cantidad, 0);
}

// Suma unidades de un producto. Si no estaba en el carrito, lo agrega.
function agregarAlCarrito(productoId, cantidad = 1) {
  const items = leerCarrito();
  const item = items.find((i) => i.productoId === productoId);
  if (item) {
    item.cantidad += cantidad;
  } else {
    items.push({ productoId: productoId, cantidad: cantidad });
  }
  guardarCarrito(items);
}

// Cambia la cantidad de un producto. Si queda en 0 o menos, lo quita del carrito.
function cambiarCantidad(productoId, cantidad) {
  if (cantidad <= 0) {
    quitarDelCarrito(productoId);
    return;
  }
  const items = leerCarrito();
  const item = items.find((i) => i.productoId === productoId);
  if (item) {
    item.cantidad = cantidad;
    guardarCarrito(items);
  }
}

function quitarDelCarrito(productoId) {
  guardarCarrito(leerCarrito().filter((item) => item.productoId !== productoId));
}

function vaciarCarrito() {
  localStorage.removeItem(CLAVE_CARRITO);
}
