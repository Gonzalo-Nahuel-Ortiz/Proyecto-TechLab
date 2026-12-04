-- limpiar.sql
-- Deja la base vacía para volver a empezar: sirve antes de correr de nuevo pruebas.http
-- o antes de cargar datos-ejemplo.sql.
-- ATENCIÓN: BORRA TODOS LOS DATOS (pedidos, productos y categorías). No se puede deshacer.
--
-- El orden importa por las claves foráneas: primero las tablas que apuntan a otras
-- (lineas_pedido -> pedidos y productos, productos -> categorias) y al final categorias.

USE techlab;

DELETE FROM lineas_pedido;
DELETE FROM pedidos;
DELETE FROM productos;
DELETE FROM categorias;

-- Los ids vuelven a empezar desde 1
ALTER TABLE lineas_pedido AUTO_INCREMENT = 1;
ALTER TABLE pedidos AUTO_INCREMENT = 1;
ALTER TABLE productos AUTO_INCREMENT = 1;
ALTER TABLE categorias AUTO_INCREMENT = 1;
