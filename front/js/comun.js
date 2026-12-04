// Funciones de ayuda que usan las dos páginas (tienda y administración).

// Formato de precios en pesos argentinos, por ejemplo: $ 3.500,50
const formatoPesos = new Intl.NumberFormat("es-AR", { style: "currency", currency: "ARS" });

function formatearPrecio(valor) {
  return formatoPesos.format(valor);
}

// Crea un elemento HTML con una clase y un texto.
// Se usa textContent (y no innerHTML) para mostrar datos: si un nombre trae HTML,
// se ve como texto y no se ejecuta en la página.
function crearElemento(etiqueta, clase, texto) {
  const elemento = document.createElement(etiqueta);
  if (clase) {
    elemento.className = clase;
  }
  if (texto !== undefined && texto !== null) {
    elemento.textContent = texto;
  }
  return elemento;
}

// Crea un botón que ejecuta una función al hacer clic
function crearBoton(texto, clase, alHacerClic) {
  const boton = crearElemento("button", clase, texto);
  boton.type = "button";
  boton.addEventListener("click", alHacerClic);
  return boton;
}

// Imagen de un producto. Si no tiene URL o la imagen no carga, muestra un cuadro gris "Sin imagen".
function crearImagenProducto(url, textoAlternativo, clase) {
  if (!url) {
    return crearSinImagen(clase);
  }
  const imagen = document.createElement("img");
  imagen.className = clase;
  imagen.alt = textoAlternativo;
  imagen.loading = "lazy";
  // Si la URL falla, se reemplaza la imagen por el cuadro gris
  imagen.addEventListener("error", () => imagen.replaceWith(crearSinImagen(clase)));
  imagen.src = url;
  return imagen;
}

function crearSinImagen(clase) {
  return crearElemento("div", clase + " sin-imagen", "Sin imagen");
}

// ---------- Avisos ----------

let temporizadorAviso = null;

// Muestra un aviso arriba de la página. tipo: "error" (por defecto) o "exito".
// Los de éxito se ocultan solos a los 5 segundos; los de error quedan hasta cerrarlos.
function mostrarAviso(mensaje, tipo = "error") {
  const aviso = document.getElementById("aviso");
  aviso.className = "aviso aviso-" + tipo;
  aviso.querySelector(".aviso-texto").textContent = mensaje;
  aviso.hidden = false;
  clearTimeout(temporizadorAviso);
  if (tipo === "exito") {
    temporizadorAviso = setTimeout(ocultarAviso, 5000);
  }
}

function ocultarAviso() {
  document.getElementById("aviso").hidden = true;
}

// Botón × para cerrar el aviso
document.querySelector("#aviso .aviso-cerrar").addEventListener("click", ocultarAviso);
