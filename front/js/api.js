// Comunicación con la API REST de TechLab. La usan las dos páginas (tienda y administración).

// URL base de la API. Es lo único que hay que cambiar si la API corre en otro puerto.
const API_URL = "http://localhost:8080/api";

/**
 * Ayuda para usar fetch: manda y recibe JSON.
 * Si la respuesta no es ok, lanza un Error con el "mensaje" de la API (ErrorResponse).
 * El error trae además "status" (código HTTP) y "errores" (campo -> mensaje, solo en
 * errores de validación).
 */
async function pedirApi(ruta, metodo = "GET", cuerpo) {
  const opciones = { method: metodo, headers: {} };
  if (cuerpo !== undefined) {
    opciones.headers["Content-Type"] = "application/json";
    opciones.body = JSON.stringify(cuerpo);
  }

  let respuesta;
  try {
    respuesta = await fetch(API_URL + ruta, opciones);
  } catch (error) {
    // fetch solo falla acá si no hubo respuesta: API apagada, otro puerto o CORS bloqueado
    throw new Error("No se pudo conectar con la API. ¿Está levantada?");
  }

  // 204 No Content: salió bien y no hay cuerpo (por ejemplo, después de un DELETE)
  if (respuesta.status === 204) {
    return null;
  }

  const datos = await leerJson(respuesta);

  if (!respuesta.ok) {
    const error = new Error(datos && datos.mensaje ? datos.mensaje : "Error " + respuesta.status);
    error.status = respuesta.status;
    error.errores = datos && datos.errores ? datos.errores : null;
    throw error;
  }
  return datos;
}

// Lee el cuerpo de la respuesta como JSON. Si está vacío o no es JSON, devuelve null.
async function leerJson(respuesta) {
  const texto = await respuesta.text();
  if (!texto) {
    return null;
  }
  try {
    return JSON.parse(texto);
  } catch (error) {
    return null;
  }
}

// ---------- Categorías ----------

function listarCategorias() {
  return pedirApi("/categorias");
}

function crearCategoria(categoria) {
  return pedirApi("/categorias", "POST", categoria);
}

function actualizarCategoria(id, categoria) {
  return pedirApi("/categorias/" + id, "PUT", categoria);
}

function eliminarCategoria(id) {
  return pedirApi("/categorias/" + id, "DELETE");
}

// ---------- Productos ----------

// Lista productos. Los dos filtros son opcionales.
// La API aplica un filtro por vez (si recibe los dos, usa el nombre). Por eso, si hay nombre
// y categoría, se pide por nombre y la categoría se filtra acá.
async function listarProductos(nombre = "", categoriaId = "") {
  if (nombre) {
    const productos = await pedirApi("/productos?nombre=" + encodeURIComponent(nombre));
    if (categoriaId) {
      return productos.filter((producto) => producto.categoria.id === Number(categoriaId));
    }
    return productos;
  }
  if (categoriaId) {
    return pedirApi("/productos?categoriaId=" + encodeURIComponent(categoriaId));
  }
  return pedirApi("/productos");
}

function obtenerProducto(id) {
  return pedirApi("/productos/" + id);
}

function crearProducto(producto) {
  return pedirApi("/productos", "POST", producto);
}

function actualizarProducto(id, producto) {
  return pedirApi("/productos/" + id, "PUT", producto);
}

function eliminarProducto(id) {
  return pedirApi("/productos/" + id, "DELETE");
}

// ---------- Carrito y pedidos ----------

// items: lista de { productoId, cantidad }. Devuelve las líneas, las unidades y el total.
function resumirCarrito(items) {
  return pedirApi("/carrito/resumen", "POST", { items: items });
}

// Confirma la compra: la API crea el pedido y descuenta el stock
function crearPedido(items) {
  return pedirApi("/pedidos", "POST", { items: items });
}

function listarPedidos() {
  return pedirApi("/pedidos");
}

function obtenerPedido(id) {
  return pedirApi("/pedidos/" + id);
}
