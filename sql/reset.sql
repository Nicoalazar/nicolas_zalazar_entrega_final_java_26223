-- Borra todas las tablas del proyecto (útil antes de grabar el video).
-- Después de ejecutarlo, al arrancar la app Hibernate vuelve a crear las tablas
-- (ddl-auto=update) y DatosIniciales carga los datos de prueba con ids desde 1.
-- Funciona aunque alguna tabla todavía no exista.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS linea_pedido, pedido, producto, categoria, usuario;
SET FOREIGN_KEY_CHECKS = 1;
