// Página de la tienda: catálogo con filtros y panel del carrito.
// Usa api.js (llamadas a la API), comun.js (ayudas y avisos) y carrito.js (localStorage).

// Productos que se están mostrando en el catálogo
let productosCatalogo = [];
// Últimos datos conocidos de cada producto (id -> producto). El carrito los usa para el
// nombre y el stock cuando el resumen de la API no está disponible.
const productosConocidos = new Map();
// Número de la última consulta del resumen. Si las respuestas llegan desordenadas
// (por ejemplo, al tocar "+" muy rápido), solo se muestra la última.
let ultimaConsulta = 0;

// Elementos de la página
const formFiltros = document.getElementById("form-filtros");
const inputBuscar = document.getElementById("buscar");
const selectCategoria = document.getElementById("filtro-categoria");
const botonLimpiar = document.getElementById("limpiar-filtros");
const grilla = document.getElementById("grilla-productos");
const mensajeCatalogo = document.getElementById("mensaje-catalogo");

const contadorCarrito = document.getElementById("contador-carrito");
const carritoVacio = document.getElementById("carrito-vacio");
const carritoError = document.getElementById("carrito-error");
const listaCarrito = document.getElementById("lineas-carrito");
const carritoPie = document.getElementById("carrito-pie");
const carritoUnidades = document.getElementById("carrito-unidades");
const carritoTotal = document.getElementById("carrito-total");
const botonVaciar = document.getElementById("vaciar-carrito");
const botonConfirmar = document.getElementById("confirmar-compra");

iniciar();

async function iniciar() {
  formFiltros.addEventListener("submit", (evento) => {
    evento.preventDefault(); // Que el formulario no recargue la página
    cargarCatalogo();
  });
  selectCategoria.addEventListener("change", cargarCatalogo);
  botonLimpiar.addEventListener("click", () => {
    inputBuscar.value = "";
    selectCategoria.value = "";
    cargarCatalogo();
  });
  botonVaciar.addEventListener("click", () => {
    vaciarCarrito();
    carritoCambio();
  });
  botonConfirmar.addEventListener("click", confirmarCompra);
  // Si el carrito cambia en otra pestaña, se actualiza también esta
  window.addEventListener("storage", (evento) => {
    if (evento.key === CLAVE_CARRITO) {
      carritoCambio();
    }
  });

  await cargarCategorias();
  await cargarCatalogo();
  actualizarCarrito();
}

// Se llama cada vez que cambia el carrito: redibuja los botones del catálogo y pide el resumen
function carritoCambio() {
  dibujarCatalogo();
  actualizarCarrito();
}

// ---------- Catálogo ----------

async function cargarCategorias() {
  try {
    const categorias = await listarCategorias();
    for (const categoria of categorias) {
      const opcion = crearElemento("option", "", categoria.nombre);
      opcion.value = categoria.id;
      selectCategoria.append(opcion);
    }
  } catch (error) {
    mostrarAviso(error.message);
  }
}

async function cargarCatalogo() {
  const nombre = inputBuscar.value.trim();
  const categoriaId = selectCategoria.value;
  try {
    productosCatalogo = await listarProductos(nombre, categoriaId);
    for (const producto of productosCatalogo) {
      productosConocidos.set(producto.id, producto);
    }
    if (nombre || categoriaId) {
      mensajeCatalogo.textContent = "No hay productos que coincidan con la búsqueda.";
    } else {
      mensajeCatalogo.textContent = "Todavía no hay productos cargados.";
    }
  } catch (error) {
    productosCatalogo = [];
    mensajeCatalogo.textContent = "No se pudo cargar el catálogo.";
    mostrarAviso(error.message);
  }
  dibujarCatalogo();
}

function dibujarCatalogo() {
  grilla.replaceChildren(); // Borra las tarjetas anteriores
  mensajeCatalogo.hidden = productosCatalogo.length > 0;
  for (const producto of productosCatalogo) {
    grilla.append(crearTarjeta(producto));
  }
}

function crearTarjeta(producto) {
  const tarjeta = crearElemento("article", "tarjeta");
  tarjeta.append(crearImagenProducto(producto.imagenUrl, producto.nombre, "tarjeta-imagen"));

  const cuerpo = crearElemento("div", "tarjeta-cuerpo");
  cuerpo.append(crearElemento("span", "etiqueta", producto.categoria.nombre));
  cuerpo.append(crearElemento("h3", "", producto.nombre));
  if (producto.descripcion) {
    cuerpo.append(crearElemento("p", "descripcion", producto.descripcion));
  }
  cuerpo.append(crearElemento("p", "precio", formatearPrecio(producto.precio)));
  if (producto.stock > 0) {
    cuerpo.append(crearElemento("p", "stock", "Stock disponible: " + producto.stock));
  } else {
    cuerpo.append(crearElemento("p", "stock stock-agotado", "Sin stock"));
  }

  const boton = crearBoton("Agregar al carrito", "boton boton-primario", () => agregarProducto(producto));
  if (producto.stock === 0) {
    boton.textContent = "Sin stock";
    boton.disabled = true;
  } else if (cantidadEnCarrito(producto.id) >= producto.stock) {
    // Ya está todo el stock en el carrito: no se puede agregar más
    boton.textContent = "Máximo en el carrito";
    boton.disabled = true;
  }
  cuerpo.append(boton);

  tarjeta.append(cuerpo);
  return tarjeta;
}

function agregarProducto(producto) {
  if (cantidadEnCarrito(producto.id) + 1 > producto.stock) {
    mostrarAviso(`No hay más stock de "${producto.nombre}". Disponible: ${producto.stock}`);
    return;
  }
  agregarAlCarrito(producto.id, 1);
  mostrarAviso(`"${producto.nombre}" se agregó al carrito`, "exito");
  carritoCambio();
}

// ---------- Carrito ----------

// Pide los totales a la API y redibuja el panel. El total NO se calcula en el front.
async function actualizarCarrito() {
  const items = leerCarrito();
  contadorCarrito.textContent = unidadesEnCarrito();

  // Carrito vacío: no hace falta llamar a la API
  if (items.length === 0) {
    ultimaConsulta++; // Descarta cualquier respuesta que todavía esté en camino
    dibujarCarrito(items, null, null, []);
    return;
  }

  const consulta = ++ultimaConsulta;
  try {
    const resumen = await resumirCarrito(items);
    if (consulta !== ultimaConsulta) return; // Llegó tarde: ya hay una consulta más nueva
    dibujarCarrito(items, resumen, null, []);
  } catch (error) {
    if (consulta !== ultimaConsulta) return;
    mostrarAviso(error.message);
    // El stock o los productos cambiaron: se recarga el catálogo para mostrar los datos actuales
    cargarCatalogo();
    // 404: algún producto ya no existe. Se busca cuál para ofrecer quitarlo.
    let inexistentes = [];
    if (error.status === 404) {
      inexistentes = await buscarProductosInexistentes(items);
      if (consulta !== ultimaConsulta) return;
    }
    dibujarCarrito(items, null, error, inexistentes);
  }
}

// Revisa uno por uno los productos del carrito y devuelve los ids que ya no existen en la API
async function buscarProductosInexistentes(items) {
  const inexistentes = [];
  for (const item of items) {
    try {
      const producto = await obtenerProducto(item.productoId);
      productosConocidos.set(producto.id, producto); // De paso se actualiza su stock
    } catch (error) {
      if (error.status === 404) {
        inexistentes.push(item.productoId);
      }
    }
  }
  return inexistentes;
}

// Dibuja el panel del carrito.
// resumen: lo que devolvió la API (o null si falló). error: el error de la API (o null).
function dibujarCarrito(items, resumen, error, inexistentes) {
  listaCarrito.replaceChildren();
  const vacio = items.length === 0;
  carritoVacio.hidden = !vacio;
  carritoPie.hidden = vacio;

  carritoError.hidden = !error;
  if (error) {
    carritoError.textContent = error.message;
    if (inexistentes.length > 0) {
      carritoError.textContent += ". Quitá del carrito los productos marcados para continuar.";
    } else {
      carritoError.textContent += ". Corregí el carrito para continuar.";
    }
  }
  if (vacio) {
    return;
  }

  // Líneas del resumen por id de producto, para buscar el precio y el subtotal de cada una
  const lineasResumen = new Map();
  if (resumen) {
    for (const linea of resumen.lineas) {
      lineasResumen.set(linea.productoId, linea);
    }
  }

  for (const item of items) {
    const noExiste = inexistentes.includes(item.productoId);
    listaCarrito.append(crearLineaCarrito(item, lineasResumen.get(item.productoId), noExiste));
  }

  carritoUnidades.textContent = resumen ? resumen.cantidadTotal : "—";
  carritoTotal.textContent = resumen ? formatearPrecio(resumen.total) : "—";
  // Solo se puede comprar si la API validó el carrito
  botonConfirmar.disabled = !resumen;
}

// Una línea del carrito. "linea" es la del resumen de la API (puede no estar si hubo error).
function crearLineaCarrito(item, linea, noExiste) {
  const id = item.productoId;
  const producto = productosConocidos.get(id);
  let nombre = "Producto #" + id;
  if (linea) {
    nombre = linea.nombre;
  } else if (producto) {
    nombre = producto.nombre;
  }

  const li = crearElemento("li", noExiste ? "linea-carrito linea-inexistente" : "linea-carrito");

  const info = crearElemento("div", "linea-info");
  info.append(crearElemento("span", "linea-nombre", nombre));
  if (linea) {
    info.append(crearElemento("span", "linea-precio", formatearPrecio(linea.precioUnitario) + " c/u"));
  }
  if (noExiste) {
    info.append(crearElemento("span", "linea-aviso", "Este producto ya no existe"));
  }

  const controles = crearElemento("div", "linea-controles");
  const botonMenos = crearBoton("−", "boton boton-secundario boton-chico", () => restarUnidad(id));
  botonMenos.setAttribute("aria-label", "Restar una unidad de " + nombre);
  const botonMas = crearBoton("+", "boton boton-secundario boton-chico", () => sumarUnidad(id));
  botonMas.setAttribute("aria-label", "Sumar una unidad de " + nombre);
  botonMas.disabled = noExiste;
  controles.append(botonMenos, crearElemento("span", "linea-cantidad", String(item.cantidad)), botonMas);

  const subtotal = crearElemento("span", "linea-subtotal", linea ? formatearPrecio(linea.subtotal) : "—");

  const botonQuitar = noExiste
    ? crearBoton("Quitar del carrito", "boton boton-peligro boton-chico linea-quitar", () => quitarProducto(id))
    : crearBoton("Quitar", "boton-link linea-quitar", () => quitarProducto(id));

  li.append(info, controles, subtotal, botonQuitar);
  return li;
}

function sumarUnidad(productoId) {
  const producto = productosConocidos.get(productoId);
  const cantidad = cantidadEnCarrito(productoId);
  // Si se conoce el stock, no se deja pasar de ahí. Igual la API lo vuelve a validar.
  if (producto && cantidad + 1 > producto.stock) {
    mostrarAviso(`No hay más stock de "${producto.nombre}". Disponible: ${producto.stock}`);
    return;
  }
  cambiarCantidad(productoId, cantidad + 1);
  carritoCambio();
}

function restarUnidad(productoId) {
  cambiarCantidad(productoId, cantidadEnCarrito(productoId) - 1);
  carritoCambio();
}

function quitarProducto(productoId) {
  quitarDelCarrito(productoId);
  carritoCambio();
}

// "Confirmar compra": la API crea el pedido y descuenta el stock
async function confirmarCompra() {
  const items = leerCarrito();
  if (items.length === 0) {
    return;
  }
  botonConfirmar.disabled = true; // Evita confirmar dos veces con un doble clic
  try {
    const pedido = await crearPedido(items);
    vaciarCarrito();
    mostrarAviso(`Pedido #${pedido.id} confirmado. Total: ${formatearPrecio(pedido.total)}`, "exito");
  } catch (error) {
    // Si falla, el carrito NO se vacía, para que el usuario pueda corregirlo
    mostrarAviso(error.message);
  }
  // En los dos casos se recarga el catálogo, para ver el stock actualizado
  await cargarCatalogo();
  actualizarCarrito();
}
