-- datos-ejemplo.sql
-- Carga categorías y productos de ejemplo de un kiosco/almacén para probar la tienda.
-- Antes de correrlo:
--   1. La app tiene que haberse iniciado al menos una vez, para que Hibernate cree las tablas.
--   2. Las tablas tienen que estar vacías (correr antes sql/limpiar.sql), porque los productos
--      usan los ids 1 a 4 de las categorías.
-- Los productos no tienen imagen: la tienda muestra un cuadro gris "Sin imagen".

USE techlab;
SET NAMES utf8mb4; -- para que los acentos y la ñ se guarden bien

INSERT INTO categorias (id, nombre, descripcion) VALUES
  (1, 'Bebidas', 'Gaseosas, aguas y jugos'),
  (2, 'Golosinas', 'Alfajores, chocolates y caramelos'),
  (3, 'Almacén', 'Yerba, fideos, arroz y otros básicos'),
  (4, 'Lácteos', 'Leche, yogur y dulce de leche');

INSERT INTO productos (nombre, descripcion, precio, stock, categoria_id) VALUES
  ('Gaseosa cola 2,25 L', 'Botella retornable', 3800.00, 24, 1),
  ('Agua mineral sin gas 1,5 L', 'Agua de manantial', 1500.00, 36, 1),
  ('Jugo de naranja 1 L', 'Jugo exprimido en caja', 2300.00, 12, 1),
  ('Alfajor triple de chocolate', 'Relleno de dulce de leche', 1200.00, 40, 2),
  ('Chocolate con leche 100 g', 'Tableta clásica', 2800.00, 15, 2),
  ('Caramelos masticables x 10', 'Sabores frutales surtidos', 700.00, 50, 2),
  ('Yerba mate 1 kg', 'Con palo, molienda tradicional', 4500.00, 18, 3),
  ('Fideos spaghetti 500 g', 'Pasta seca de sémola', 1600.00, 30, 3),
  ('Arroz largo fino 1 kg', 'Tipo 00000', 1900.00, 25, 3),
  ('Leche entera 1 L', 'Sachet', 1700.00, 20, 4),
  ('Dulce de leche 400 g', 'Clásico, en pote', 3200.00, 10, 4);
