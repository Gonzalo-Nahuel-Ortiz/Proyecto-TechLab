# TechLab - API REST de un ecommerce

Proyecto Final Integrador del curso **Back-End Java (Talento Tech)**.

Es la API REST de un ecommerce de kiosco/almacén, hecha con Spring Boot y MySQL, más un
frontend en HTML, CSS y JavaScript que la consume. Permite administrar categorías y productos,
armar un carrito y confirmar pedidos que descuentan el stock.

## Tecnologías

| Tecnología | Versión | Para qué se usa |
|---|---|---|
| Java | 17 (`java.version` del pom.xml) | Lenguaje |
| Spring Boot | 4.2.0 | Framework de la API (Spring Web MVC, Tomcat embebido) |
| Spring Data JPA + Hibernate | Hibernate 7.4.15 (lo trae Spring Boot 4.2.0) | Guardar y leer las entidades en MySQL |
| MySQL | 8 (driver `mysql-connector-j` 26.10.0) | Base de datos |
| Bean Validation (Hibernate Validator) | 9.1.6 | Validaciones en las entidades (`@NotBlank`, `@Positive`, etc.) |
| springdoc-openapi | 3.2.1 | Documentación con Swagger UI |
| Maven Wrapper | incluido (`mvnw`, `mvnw.cmd`) | Compilar y ejecutar sin instalar Maven |
| HTML, CSS y JavaScript | sin librerías | Frontend (carpeta `front/`) |

Las versiones de Hibernate, Hibernate Validator y el driver de MySQL no se escriben en el
pom.xml: las define Spring Boot 4.2.0.

## Requisitos previos

- **JDK 17 o superior.**
- **MySQL 8** instalado y corriendo en `localhost:3306`.
- **VS Code** con las extensiones (opcionales):
  - **REST Client**, para correr las pruebas de `pruebas.http`.
  - **Live Server**, para abrir el frontend.

## Configuración

La API se conecta a MySQL con dos variables de entorno. Así la contraseña no queda escrita en
el código ni se sube a Git:

| Variable | Valor | Por defecto |
|---|---|---|
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de ese usuario | vacía |

En Windows se definen una sola vez desde PowerShell (quedan guardadas para tu usuario):

```powershell
[Environment]::SetEnvironmentVariable('DB_USER', 'root', 'User')
[Environment]::SetEnvironmentVariable('DB_PASSWORD', 'tu_contraseña', 'User')
```

Después hay que **cerrar y volver a abrir la terminal o VS Code**, porque los programas que ya
estaban abiertos no ven las variables nuevas.

No hace falta crear la base ni las tablas a mano:

- La base `techlab` se crea sola gracias a `createDatabaseIfNotExist=true` en la URL de conexión.
- Las tablas las crea y actualiza Hibernate según las entidades (`spring.jpa.hibernate.ddl-auto=update`).

Toda la configuración está en `src/main/resources/application.properties`.

## Cómo ejecutar

Desde la carpeta del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o Mac:

```bash
./mvnw spring-boot:run
```

La API queda en **http://localhost:8080**. Por ejemplo, http://localhost:8080/api/productos
devuelve la lista de productos.

Para tener productos para probar, con la app iniciada al menos una vez, se puede correr
`sql/datos-ejemplo.sql` (ver [Scripts SQL](#scripts-sql)).

## Frontend

Está en la carpeta `front/`:

1. Con la API corriendo, abrir `front/index.html` en VS Code.
2. Clic derecho → **Open with Live Server**. Se abre en `http://127.0.0.1:5500` (o `localhost:5500`).

La API solo acepta llamadas del navegador desde esos dos orígenes (CORS). Si el frontend corre
en otro puerto, hay que agregarlo en `app.cors.origenes-permitidos` de `application.properties`.

Tiene dos páginas:

- **Tienda (`index.html`):** muestra el catálogo con precio y stock, permite filtrar por nombre y
  por categoría, y agregar productos al carrito. El carrito muestra el resumen con los totales
  que calcula la API y permite confirmar la compra, que crea el pedido y descuenta el stock.
- **Administración (`admin.html`):** alta, edición y baja de categorías y productos, y la lista
  de pedidos confirmados con su detalle.

El carrito se guarda en el navegador con **localStorage**, así no se pierde al recargar la
página. Recién al confirmar la compra se guarda en la base como pedido.

La dirección de la API está en la constante `API_URL` de `front/js/api.js`
(`http://localhost:8080/api`). Es lo único que hay que cambiar si la API corre en otro puerto.

## Documentación (Swagger)

Con la API corriendo, la documentación interactiva está en
**http://localhost:8080/swagger-ui.html**. Ahí se ven todos los endpoints, sus parámetros, los
modelos y los códigos de respuesta, y se pueden probar con el botón **Try it out**.

El JSON de OpenAPI está en http://localhost:8080/v3/api-docs.

## Endpoints

Todas las rutas empiezan con `/api`. Los cuerpos y respuestas son JSON.

| Método | Ruta | Descripción | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/categorias` | Listar todas las categorías | 200 | - |
| GET | `/api/categorias/{id}` | Obtener una categoría por id | 200 | 400, 404 |
| POST | `/api/categorias` | Crear una categoría | 201 | 400, 409 |
| PUT | `/api/categorias/{id}` | Actualizar una categoría | 200 | 400, 404, 409 |
| DELETE | `/api/categorias/{id}` | Eliminar una categoría (409 si tiene productos) | 204 | 400, 404, 409 |
| GET | `/api/productos` | Listar productos. Filtros opcionales: `?nombre=texto` o `?categoriaId=1` | 200 | 400, 404 |
| GET | `/api/productos/{id}` | Obtener un producto por id | 200 | 400, 404 |
| POST | `/api/productos` | Crear un producto (la categoría va como `"categoria": { "id": 1 }`) | 201 | 400, 404, 409 |
| PUT | `/api/productos/{id}` | Actualizar un producto | 200 | 400, 404, 409 |
| DELETE | `/api/productos/{id}` | Eliminar un producto (409 si figura en pedidos) | 204 | 400, 404, 409 |
| POST | `/api/carrito/resumen` | Validar el carrito y calcular los totales (no descuenta stock) | 200 | 400, 404 |
| POST | `/api/pedidos` | Confirmar el carrito como pedido (descuenta el stock) | 201 | 400, 404 |
| GET | `/api/pedidos` | Listar todos los pedidos | 200 | - |
| GET | `/api/pedidos/{id}` | Obtener un pedido por id | 200 | 400, 404 |

Los `POST` que crean algo (201) devuelven el header `Location` con la URL del recurso nuevo.
No hay `PUT` ni `DELETE` de pedidos: un pedido confirmado no se modifica.

Ejemplo de cuerpo para crear un producto:

```json
{
  "nombre": "Yerba mate 1 kg",
  "descripcion": "Con palo",
  "precio": 4500,
  "stock": 18,
  "imagenUrl": "https://ejemplo.com/yerba.jpg",
  "categoria": { "id": 3 }
}
```

Ejemplo de cuerpo para el carrito (`/api/carrito/resumen` y `/api/pedidos`):

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 4, "cantidad": 3 }
  ]
}
```

## Errores

Todos los errores devuelven el mismo formato JSON (`ErrorResponse`). Un error común, por
ejemplo `GET /api/categorias/999`:

```json
{
  "timestamp": "2026-12-04T13:48:46.3932334",
  "status": 404,
  "error": "Not Found",
  "mensaje": "No existe la categoría con id 999"
}
```

Un error de validación trae además `"errores"`, con el campo que falló y por qué. Por ejemplo,
`POST /api/productos` con precio 0 y sin categoría:

```json
{
  "timestamp": "2026-12-04T13:48:46.4480962",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay datos inválidos en la solicitud",
  "errores": {
    "precio": "El precio debe ser mayor a 0",
    "categoria": "La categoría es obligatoria"
  }
}
```

El `GlobalExceptionHandler` (`@RestControllerAdvice`) convierte cada excepción en su código HTTP:

| Excepción | Código | Cuándo pasa |
|---|---|---|
| `RecursoNoEncontradoException` | 404 | El id de categoría, producto o pedido no existe |
| `RecursoDuplicadoException` | 409 | Ya existe una categoría o un producto con ese nombre |
| `OperacionNoPermitidaException` | 409 | Borrar una categoría con productos o un producto que figura en pedidos |
| `StockInsuficienteException` | 400 | El carrito pide más unidades que el stock disponible |
| `DatoInvalidoException` | 400 | Un dato pasa las anotaciones pero no sirve (por ejemplo, categoría sin id) |
| `MethodArgumentNotValidException` | 400 | Falla un `@Valid` (trae el detalle en `"errores"`) |
| `HttpMessageNotReadableException` | 400 | JSON mal escrito o un campo con tipo incorrecto |
| `MethodArgumentTypeMismatchException` | 400 | Un parámetro de la URL con tipo incorrecto (por ejemplo, `/api/categorias/abc`) |
| `DataIntegrityViolationException` | 409 | MySQL rechaza el dato por una restricción (por ejemplo, "Panaderia" y "Panadería") |
| Errores propios de Spring MVC | el suyo | Ruta inexistente (404), método no soportado (405), etc. |
| Cualquier otra excepción | 500 | Error inesperado. El detalle va al log, no al cliente |

## Estructura del proyecto

```
src/main/java/com/techlab/api/
├── TechlabApiApplication.java  → punto de entrada: arranca Spring Boot
├── config/                     → configuración: CORS y Swagger (OpenAPI)
├── controller/                 → endpoints REST: reciben la petición y devuelven la respuesta
├── dto/                        → objetos de entrada/salida que no son tablas (carrito, pedido, errores)
├── exception/                  → excepciones propias y el GlobalExceptionHandler
├── model/                      → entidades JPA: Categoria, Producto, Pedido, LineaPedido
├── repository/                 → interfaces de Spring Data JPA para acceder a MySQL
└── service/                    → lógica de negocio y validaciones
src/main/resources/
└── application.properties      → conexión a MySQL, JPA, CORS y Swagger
front/
├── index.html, admin.html      → páginas de la tienda y de la administración
├── css/estilos.css             → estilos
└── js/                         → api.js (llamadas a la API), carrito.js, tienda.js, admin.js, comun.js
sql/                            → limpiar.sql y datos-ejemplo.sql
pruebas.http                    → 50 pruebas de la API para REST Client
```

Recorrido de una petición: el **controller** recibe la petición HTTP y llama al **service**.
El service aplica las reglas de negocio (nombres repetidos, stock, etc.) y usa el
**repository**, que con JPA/Hibernate traduce cada operación a SQL sobre **MySQL**. El resultado
vuelve por el mismo camino y el controller lo devuelve como JSON. Si algo falla, el service lanza
una excepción y el `GlobalExceptionHandler` arma la respuesta de error.

## Pruebas

`pruebas.http` tiene 50 pruebas de todos los endpoints, con el código HTTP esperado en el título
de cada una (por ejemplo `### Id inexistente -> 404`).

1. Instalar la extensión **REST Client** en VS Code.
2. Levantar la API.
3. Abrir `pruebas.http` y hacer clic en **Send Request** sobre cada petición, en orden de arriba
   hacia abajo (algunas usan el id de algo creado en una petición anterior).

**Antes de volver a correrlo hay que ejecutar `sql/limpiar.sql`.** La sección de pedidos deja
datos que no se pueden borrar desde la API, y al repetir los nombres las altas darían 409.

## Scripts SQL

| Script | Qué hace |
|---|---|
| `sql/limpiar.sql` | Vacía `lineas_pedido`, `pedidos`, `productos` y `categorias` y reinicia los ids en 1. **Borra todos los datos.** |
| `sql/datos-ejemplo.sql` | Carga 4 categorías y 11 productos de kiosco/almacén. Se corre con la app iniciada al menos una vez (para que existan las tablas) y con las tablas vacías. |

Se pueden abrir y ejecutar en MySQL Workbench, o desde la terminal con el cliente `mysql`:

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "source sql/limpiar.sql"
mysql -u root -p --default-character-set=utf8mb4 -e "source sql/datos-ejemplo.sql"
```

## Cómo se cumple cada requisito

**Consigna:**

| Requisito | Dónde está resuelto |
|---|---|
| CRUD de productos | `controller/ProductoController.java`, `service/ProductoService.java`, `model/Producto.java` |
| CRUD de categorías | `controller/CategoriaController.java`, `service/CategoriaService.java`, `model/Categoria.java` |
| Carrito de compras y pedidos | `controller/CarritoController.java`, `controller/PedidoController.java`, `service/PedidoService.java`, `model/Pedido.java`, `model/LineaPedido.java`, `front/js/carrito.js` |
| CORS | `config/CorsConfig.java` y `app.cors.origenes-permitidos` en `application.properties` |
| Frontend que consume la API | carpeta `front/` |
| Git | historial de commits del repositorio y el tag `pre-entrega` |
| Buenas prácticas / POO | capas separadas; entidades con atributos `private` y getters/setters; inyección de dependencias por constructor; DTOs para el carrito y los pedidos; excepciones propias que heredan de `RuntimeException` |
| Documentación con Swagger | `config/OpenApiConfig.java`, anotaciones en los controllers, `/swagger-ui.html` |

**Checklist:**

| Punto | Dónde está resuelto |
|---|---|
| Arquitectura en capas | paquetes `controller`, `service`, `repository` y `model` |
| Códigos HTTP correctos | controllers (200, 201 con `Location`, 204) y `exception/GlobalExceptionHandler.java` (400, 404, 409, 500) |
| Validaciones en las entidades | `model/Categoria.java` y `model/Producto.java` (`@NotBlank`, `@Size`, `@Positive`, `@PositiveOrZero`, `@NotNull`); `dto/CarritoRequest.java` y `dto/ItemCarritoRequest.java` |
| Excepciones propias + `@RestControllerAdvice` | carpeta `exception/` |
| `application.properties` | `src/main/resources/application.properties` |
| README | este archivo |

## Limitaciones conocidas

- **Compras simultáneas:** si dos personas confirman a la vez una compra del mismo producto,
  las dos podrían leer el mismo stock y dejarlo negativo. Se resolvería con un campo `@Version`
  en `Producto` (bloqueo optimista) o bloqueando la fila al leerla.
- **Un solo filtro a la vez:** `GET /api/productos` aplica un solo filtro (si llegan `nombre` y
  `categoriaId`, usa el nombre). La tienda combina los dos filtrando por categoría en el frontend.

## Versión anterior

La aplicación de consola de la pre-entrega quedó guardada en el tag `pre-entrega`:

```powershell
git checkout pre-entrega
```

(Para volver a la versión actual: `git checkout main`.)
