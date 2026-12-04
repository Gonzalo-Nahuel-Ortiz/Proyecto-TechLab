// Página de administración: alta, edición y baja de categorías y productos,
// y consulta de pedidos. Usa api.js (llamadas a la API) y comun.js (ayudas y avisos).

let categorias = [];
let productos = [];
// null = el formulario crea uno nuevo; un número = está editando ese id
let categoriaEditandoId = null;
let productoEditandoId = null;

// Formato de fecha argentino con hora de 24 horas, por ejemplo: 04/12/2026, 13:08
// (hourCycle "h23" evita que algunos navegadores muestren "01:08" sin a. m./p. m.)
const formatoFecha = new Intl.DateTimeFormat("es-AR", {
  day: "2-digit", month: "2-digit", year: "numeric",
  hour: "2-digit", minute: "2-digit", hourCycle: "h23",
});

// Elementos de categorías
const formCategoria = document.getElementById("form-categoria");
const tituloFormCategoria = document.getElementById("titulo-form-categoria");
const inputCategoriaNombre = document.getElementById("categoria-nombre");
const inputCategoriaDescripcion = document.getElementById("categoria-descripcion");
const botonCancelarCategoria = document.getElementById("cancelar-categoria");
const tablaCategorias = document.getElementById("tabla-categorias");

// Elementos de productos
const formProducto = document.getElementById("form-producto");
const tituloFormProducto = document.getElementById("titulo-form-producto");
const inputProductoNombre = document.getElementById("producto-nombre");
const inputProductoDescripcion = document.getElementById("producto-descripcion");
const inputProductoPrecio = document.getElementById("producto-precio");
const inputProductoStock = document.getElementById("producto-stock");
const inputProductoImagen = document.getElementById("producto-imagen");
const selectProductoCategoria = document.getElementById("producto-categoria");
const botonCancelarProducto = document.getElementById("cancelar-producto");
const tablaProductos = document.getElementById("tabla-productos");

// Elementos de pedidos
const tablaPedidos = document.getElementById("tabla-pedidos");
const detallePedido = document.getElementById("detalle-pedido");
const detalleTitulo = document.getElementById("detalle-titulo");
const detalleLineas = document.getElementById("detalle-lineas");
const detalleTotal = document.getElementById("detalle-total");

iniciar();

function iniciar() {
  formCategoria.addEventListener("submit", guardarCategoria);
  botonCancelarCategoria.addEventListener("click", salirEdicionCategoria);
  formProducto.addEventListener("submit", guardarProducto);
  botonCancelarProducto.addEventListener("click", salirEdicionProducto);
  recargarTodo();
}

// Vuelve a pedir todo a la API y redibuja las tablas y los <select>
async function recargarTodo() {
  await Promise.all([cargarCategorias(), cargarProductos(), cargarPedidos()]);
}

// ==================== Categorías ====================

async function cargarCategorias() {
  try {
    categorias = await listarCategorias();
  } catch (error) {
    categorias = [];
    mostrarAviso(error.message);
  }
  dibujarTablaCategorias();
  llenarSelectCategorias();
}

function dibujarTablaCategorias() {
  tablaCategorias.replaceChildren();
  if (categorias.length === 0) {
    tablaCategorias.append(filaVacia(4, "No hay categorías cargadas."));
    return;
  }
  for (const categoria of categorias) {
    const fila = document.createElement("tr");
    fila.append(
      celda(categoria.id),
      celda(categoria.nombre),
      celda(categoria.descripcion || "—"),
      celdaAcciones(
        crearBoton("Editar", "boton boton-secundario boton-chico", () => editarCategoria(categoria)),
        crearBoton("Eliminar", "boton boton-peligro boton-chico", () => borrarCategoria(categoria))
      )
    );
    tablaCategorias.append(fila);
  }
}

// Carga las categorías en el <select> del formulario de productos, sin perder lo elegido
function llenarSelectCategorias() {
  const elegida = selectProductoCategoria.value;
  const opcionVacia = crearElemento("option", "", "Elegí una categoría");
  opcionVacia.value = "";
  selectProductoCategoria.replaceChildren(opcionVacia);
  for (const categoria of categorias) {
    const opcion = crearElemento("option", "", categoria.nombre);
    opcion.value = categoria.id;
    selectProductoCategoria.append(opcion);
  }
  // Si la categoría elegida ya no existe, el <select> queda en "Elegí una categoría"
  selectProductoCategoria.value = elegida;
  if (selectProductoCategoria.value !== elegida) {
    selectProductoCategoria.value = "";
  }
}

async function guardarCategoria(evento) {
  evento.preventDefault(); // Que el formulario no recargue la página
  limpiarErrores(formCategoria);
  const datos = {
    nombre: inputCategoriaNombre.value,
    descripcion: textoONull(inputCategoriaDescripcion.value),
  };
  const boton = formCategoria.querySelector("[type=submit]");
  boton.disabled = true; // Evita guardar dos veces con un doble clic
  try {
    if (categoriaEditandoId === null) {
      await crearCategoria(datos);
      mostrarAviso("Categoría creada.", "exito");
    } else {
      await actualizarCategoria(categoriaEditandoId, datos);
      mostrarAviso("Categoría actualizada.", "exito");
    }
    salirEdicionCategoria();
    await recargarTodo();
  } catch (error) {
    mostrarErrorFormulario(formCategoria, error);
  } finally {
    boton.disabled = false;
  }
}

function editarCategoria(categoria) {
  categoriaEditandoId = categoria.id;
  limpiarErrores(formCategoria);
  inputCategoriaNombre.value = categoria.nombre;
  inputCategoriaDescripcion.value = categoria.descripcion || "";
  tituloFormCategoria.textContent = "Editar categoría #" + categoria.id;
  botonCancelarCategoria.hidden = false;
  formCategoria.scrollIntoView({ behavior: "smooth", block: "center" });
  inputCategoriaNombre.focus();
}

// Vuelve el formulario al modo "crear"
function salirEdicionCategoria() {
  categoriaEditandoId = null;
  formCategoria.reset();
  limpiarErrores(formCategoria);
  tituloFormCategoria.textContent = "Nueva categoría";
  botonCancelarCategoria.hidden = true;
}

async function borrarCategoria(categoria) {
  if (!confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) {
    return;
  }
  try {
    await eliminarCategoria(categoria.id);
    mostrarAviso("Categoría eliminada.", "exito");
    if (categoriaEditandoId === categoria.id) {
      salirEdicionCategoria();
    }
    await recargarTodo();
  } catch (error) {
    mostrarAviso(error.message); // Por ejemplo, el 409 de una categoría con productos
  }
}

// ==================== Productos ====================

async function cargarProductos() {
  try {
    productos = await listarProductos();
  } catch (error) {
    productos = [];
    mostrarAviso(error.message);
  }
  dibujarTablaProductos();
}

function dibujarTablaProductos() {
  tablaProductos.replaceChildren();
  if (productos.length === 0) {
    tablaProductos.append(filaVacia(6, "No hay productos cargados."));
    return;
  }
  for (const producto of productos) {
    const fila = document.createElement("tr");
    const celdaImagen = document.createElement("td");
    celdaImagen.append(crearImagenProducto(producto.imagenUrl, producto.nombre, "imagen-mini"));
    fila.append(
      celdaImagen,
      celda(producto.nombre),
      celda(producto.categoria.nombre),
      celda(formatearPrecio(producto.precio), "numero"),
      celda(producto.stock, "numero"),
      celdaAcciones(
        crearBoton("Editar", "boton boton-secundario boton-chico", () => editarProducto(producto)),
        crearBoton("Eliminar", "boton boton-peligro boton-chico", () => borrarProducto(producto))
      )
    );
    tablaProductos.append(fila);
  }
}

// Arma el objeto que espera la API a partir del formulario
function leerFormularioProducto() {
  return {
    nombre: inputProductoNombre.value,
    descripcion: textoONull(inputProductoDescripcion.value),
    precio: numeroONull(inputProductoPrecio.value),
    stock: numeroONull(inputProductoStock.value),
    imagenUrl: textoONull(inputProductoImagen.value),
    // La API espera la categoría como { "id": X }
    categoria: selectProductoCategoria.value ? { id: Number(selectProductoCategoria.value) } : null,
  };
}

async function guardarProducto(evento) {
  evento.preventDefault();
  limpiarErrores(formProducto);
  const datos = leerFormularioProducto();
  const boton = formProducto.querySelector("[type=submit]");
  boton.disabled = true;
  try {
    if (productoEditandoId === null) {
      await crearProducto(datos);
      mostrarAviso("Producto creado.", "exito");
    } else {
      await actualizarProducto(productoEditandoId, datos);
      mostrarAviso("Producto actualizado.", "exito");
    }
    salirEdicionProducto();
    await recargarTodo();
  } catch (error) {
    mostrarErrorFormulario(formProducto, error);
  } finally {
    boton.disabled = false;
  }
}

function editarProducto(producto) {
  productoEditandoId = producto.id;
  limpiarErrores(formProducto);
  inputProductoNombre.value = producto.nombre;
  inputProductoDescripcion.value = producto.descripcion || "";
  inputProductoPrecio.value = producto.precio;
  inputProductoStock.value = producto.stock;
  inputProductoImagen.value = producto.imagenUrl || "";
  selectProductoCategoria.value = producto.categoria.id;
  tituloFormProducto.textContent = "Editar producto #" + producto.id;
  botonCancelarProducto.hidden = false;
  formProducto.scrollIntoView({ behavior: "smooth", block: "center" });
  inputProductoNombre.focus();
}

function salirEdicionProducto() {
  productoEditandoId = null;
  formProducto.reset();
  limpiarErrores(formProducto);
  tituloFormProducto.textContent = "Nuevo producto";
  botonCancelarProducto.hidden = true;
}

async function borrarProducto(producto) {
  if (!confirm(`¿Eliminar el producto "${producto.nombre}"?`)) {
    return;
  }
  try {
    await eliminarProducto(producto.id);
    mostrarAviso("Producto eliminado.", "exito");
    if (productoEditandoId === producto.id) {
      salirEdicionProducto();
    }
    await recargarTodo();
  } catch (error) {
    mostrarAviso(error.message); // Por ejemplo, el 409 de un producto que figura en pedidos
  }
}

// ==================== Pedidos (solo lectura) ====================

async function cargarPedidos() {
  let pedidos = [];
  try {
    pedidos = await listarPedidos();
  } catch (error) {
    mostrarAviso(error.message);
  }
  dibujarTablaPedidos(pedidos);
}

function dibujarTablaPedidos(pedidos) {
  tablaPedidos.replaceChildren();
  if (pedidos.length === 0) {
    tablaPedidos.append(filaVacia(5, "Todavía no hay pedidos."));
    return;
  }
  for (const pedido of pedidos) {
    // Unidades del pedido = suma de las cantidades de sus líneas
    const unidades = pedido.lineas.reduce((suma, linea) => suma + linea.cantidad, 0);
    const fila = document.createElement("tr");
    fila.className = "fila-clic";
    fila.dataset.id = pedido.id;
    const celdaBoton = document.createElement("td");
    celdaBoton.append(crearBoton("Ver detalle", "boton-link", () => {}));
    fila.append(
      celda("#" + pedido.id),
      celda(formatearFecha(pedido.fecha)),
      celda(unidades, "numero"),
      celda(formatearPrecio(pedido.total), "numero"),
      celdaBoton
    );
    // Al tocar cualquier parte de la fila (incluido el botón) se ve el detalle
    fila.addEventListener("click", () => verPedido(pedido.id));
    tablaPedidos.append(fila);
  }
}

async function verPedido(id) {
  try {
    const pedido = await obtenerPedido(id);
    dibujarDetallePedido(pedido);
  } catch (error) {
    mostrarAviso(error.message);
  }
}

function dibujarDetallePedido(pedido) {
  // Marca la fila elegida en la tabla
  for (const fila of tablaPedidos.querySelectorAll("tr")) {
    fila.classList.toggle("fila-seleccionada", fila.dataset.id === String(pedido.id));
  }
  detalleTitulo.textContent = `Pedido #${pedido.id} — ${formatearFecha(pedido.fecha)}`;
  detalleLineas.replaceChildren();
  for (const linea of pedido.lineas) {
    const fila = document.createElement("tr");
    fila.append(
      celda(linea.nombre),
      celda(linea.cantidad, "numero"),
      celda(formatearPrecio(linea.precioUnitario), "numero"),
      celda(formatearPrecio(linea.subtotal), "numero")
    );
    detalleLineas.append(fila);
  }
  detalleTotal.textContent = formatearPrecio(pedido.total);
  detallePedido.hidden = false;
  detallePedido.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

// La API manda la fecha sin zona horaria (por ejemplo "2026-12-04T13:08:01.17546").
// Se toman los primeros 19 caracteres (hasta los segundos) y se interpreta como hora local.
function formatearFecha(texto) {
  return formatoFecha.format(new Date(texto.substring(0, 19)));
}

// ==================== Ayudas de tablas y formularios ====================

function celda(texto, clase) {
  return crearElemento("td", clase, String(texto));
}

function celdaAcciones(...botones) {
  const td = document.createElement("td");
  const contenedor = crearElemento("div", "acciones");
  contenedor.append(...botones);
  td.append(contenedor);
  return td;
}

function filaVacia(columnas, texto) {
  const fila = document.createElement("tr");
  const td = crearElemento("td", "mensaje-vacio", texto);
  td.colSpan = columnas;
  fila.append(td);
  return fila;
}

// Texto vacío (o solo espacios) -> null, para que la API lo guarde como "sin dato"
function textoONull(valor) {
  return valor.trim() === "" ? null : valor.trim();
}

// Campo numérico vacío -> null (la API responde "es obligatorio")
function numeroONull(valor) {
  return valor === "" ? null : Number(valor);
}

function limpiarErrores(formulario) {
  for (const lugar of formulario.querySelectorAll(".error-campo")) {
    lugar.textContent = "";
  }
  for (const control of formulario.querySelectorAll(".invalido")) {
    control.classList.remove("invalido");
  }
}

// Si la API devolvió "errores" (campo -> mensaje), muestra cada uno debajo de su campo.
// El mensaje general (por ejemplo, un 409 por nombre repetido) va al aviso de arriba.
function mostrarErrorFormulario(formulario, error) {
  mostrarAviso(error.message);
  if (!error.errores) {
    return;
  }
  for (const [campo, mensaje] of Object.entries(error.errores)) {
    const lugar = formulario.querySelector(`[data-error="${campo}"]`);
    const control = formulario.querySelector(`[name="${campo}"]`);
    if (lugar) {
      lugar.textContent = mensaje;
    }
    if (control) {
      control.classList.add("invalido");
    }
  }
}
