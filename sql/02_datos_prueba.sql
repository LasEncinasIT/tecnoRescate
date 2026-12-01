-- =====================================================================
-- TecnoRescate - Paso 2: datos de prueba
-- Opcional al principio. OBLIGATORIO en la Entrega 2: al menos un registro
-- en cada tabla y un caso completo de principio a fin. Solo datos inventados
-- (nombres de prueba y correos @example.com).
--
-- CÓMO SE USA
--   1. Ejecutad antes 01_esquema.sql entero: deja las tablas vacías.
--   2. Ejecutad este script entero. Si lo ejecutáis dos veces seguidas sin
--      el paso 1, fallará con "valor duplicado".
--
-- REGLAS PARA QUE NO FALLE
--   * El orden importa: primero las tablas a las que apuntan las FOREIGN KEY
--     (donante, grupo_fp, tarea), después las que apuntan a ellas.
--   * En una base vacía, los id AUTO_INCREMENT empiezan en 1: el primer
--     donante es el 1, el segundo el 2... Usad esos números en las FK.
--   * Una columna AUTO_INCREMENT o con DEFAULT se puede dejar fuera de la
--     lista de columnas: MySQL pone el valor.
--   * Los textos y las fechas van entre comillas simples; los números, no.
--   * Comprobad que los datos cumplen también vuestras reglas Java
--     (este script no pasa por Java: MySQL solo comprueba el DDL).
--
-- Los INSERT comentados de abajo son PLANTILLAS: quitad los "-- ",
-- cambiad los valores y añadid más filas.
-- =====================================================================
USE tecnorescate;
SET NAMES utf8mb4; -- para que las tildes y la ñ se guarden bien

-- donante (EJEMPLO RESUELTO): reciben los id 1, 2 y 3
INSERT INTO donante (nombre, apellidos, correo, rol, curso) VALUES
  ('Lucía',  'Martín Gómez',  'lucia.martin@example.com',  'Alumno',   '1º DAM'),
  ('Andrés', 'Ruiz Pérez',    'andres.ruiz@example.com',   'Profesor', NULL),
  ('Carmen', 'López Sánchez', 'carmen.lopez@example.com',  'Familiar', '2º ESO');

-- equipo: id_donante es el número de un donante de arriba
-- INSERT INTO equipo (codigo_qr, tipo, marca, modelo, id_donante) VALUES
--   ('QR-EQ-001', 'Torre', 'MarcaInventada', 'Modelo 1', 1);

-- grupo_fp
-- INSERT INTO grupo_fp (id_grupo, nombre, nivel) VALUES
--   ('DAM1', '1º DAM', 'CFGS');

-- alumno: sin id_alumno (AUTO_INCREMENT); id_grupo es un grupo de arriba
-- INSERT INTO alumno (expediente, nombre, apellidos, id_grupo) VALUES
--   ('20260001', 'Nombre', 'Apellido Inventado', 'DAM1');

-- tarea: primero las que no tienen tarea siguiente, o en el orden
-- en que se apuntan (la tarea siguiente tiene que existir antes)
-- INSERT INTO tarea (id_tarea, nombre, descripcion, id_tarea_siguiente) VALUES
--   ('T02', 'Limpieza', 'Limpieza interior', NULL),
--   ('T01', 'Triaje',   'Diagnóstico inicial', 'T02');

-- intervencion: un triaje lleva siempre observaciones
-- INSERT INTO intervencion (codigo_qr, id_tarea, id_alumno, observaciones) VALUES
--   ('QR-EQ-001', 'T01', 1, 'No arranca: revisar la fuente');

-- componente (Entrega 2): o id_donante o codigo_qr_origen, nunca los dos
-- INSERT INTO componente (codigo_qr, descripcion, id_donante, codigo_qr_origen) VALUES
--   ('QR-CMP-001', 'Memoria RAM 8 GB', 2, NULL);

-- raee (Entrega 2): un equipo que NO esté en articulo
-- INSERT INTO raee (codigo_qr, peso_kg, fecha_salida) VALUES
--   ('QR-EQ-002', 7.5, '2026-12-10');

-- articulo (Entrega 2): un equipo que NO esté en raee
-- INSERT INTO articulo (codigo_qr, precio, estado) VALUES
--   ('QR-EQ-003', 15, 'Disponible');
