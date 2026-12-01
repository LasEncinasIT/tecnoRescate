-- =====================================================================
-- TecnoRescate - Paso 0: crear la base de datos y el usuario de la aplicación
-- Ejecutar UNA sola vez como root (MySQL Workbench o consola).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS tecnorescate
  CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;

CREATE USER IF NOT EXISTS 'tecnorescate'@'localhost' IDENTIFIED BY 'tecnorescate';
GRANT ALL PRIVILEGES ON tecnorescate.* TO 'tecnorescate'@'localhost';
FLUSH PRIVILEGES;
