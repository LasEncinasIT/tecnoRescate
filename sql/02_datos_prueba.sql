-- =====================================================================
-- TecnoRescate - Paso 2 (opcional): datos de prueba
-- Id añadiendo INSERTs a medida que creéis tablas.
-- =====================================================================
USE tecnorescate;
SET NAMES utf8mb4; -- para que las tildes y la ñ se guarden bien

INSERT INTO donante (nombre, apellidos, correo, rol, curso) VALUES
  ('Lucía',  'Martín Gómez',  'lucia.martin@example.com',  'Alumno',   '1º DAM'),
  ('Andrés', 'Ruiz Pérez',    'andres.ruiz@example.com',   'Profesor', NULL),
  ('Carmen', 'López Sánchez', 'carmen.lopez@example.com',  'Familiar', '2º ESO');
