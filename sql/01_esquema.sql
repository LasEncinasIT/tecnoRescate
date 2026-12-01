-- =====================================================================
-- TecnoRescate - Paso 1: esquema (DDL)
--
-- Este es VUESTRO trabajo principal. La aplicación se adapta sola a las
-- tablas que creéis aquí: cada tabla aparece en el Explorador y en la API REST.
--
-- CONVENCIONES que necesita el esqueleto:
--   * Cada tabla tiene una PRIMARY KEY de UNA sola columna
--     (AUTO_INCREMENT o un código como el QR).
--   * Las relaciones se declaran con FOREIGN KEY: así los desplegables
--     del HTML se rellenan solos.
--   * Usad estos nombres de tabla (las clases Java de reglas dependen de ellos):
--       donante, equipo, grupo_fp, alumno, tarea, intervencion,
--       componente, raee, articulo
--   * Las restricciones (NOT NULL, UNIQUE, CHECK, ENUM) se comprueban de
--     verdad: si un dato no las cumple, la página mostrará el error.
-- =====================================================================
USE tecnorescate;
SET NAMES utf8mb4; -- para que las tildes y la ñ se guarden bien

-- ---------------------------------------------------------------------
-- EJEMPLO RESUELTO: donantes
-- ---------------------------------------------------------------------
CREATE TABLE donante (
  id_donante INT AUTO_INCREMENT PRIMARY KEY,
  nombre     VARCHAR(50)  NOT NULL,
  apellidos  VARCHAR(100) NOT NULL,
  correo     VARCHAR(120) NOT NULL UNIQUE,
  rol        ENUM('Alumno', 'Profesor', 'Familiar', 'Otros') NOT NULL,
  curso      VARCHAR(20)  NULL
);

-- ---------------------------------------------------------------------
-- TODO: equipos informáticos
--   Identificados por su código QR (QR-EQ-001...). Tipo de dispositivo
--   (Torre, Portátil, Monitor, Teclado/Ratón, Componente, Otros), marca,
--   modelo, fecha/hora de entrada y donante que lo entregó.
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: grupos de FP  (id_grupo: GB1, SMR1, ASIR1, DAM1...; nivel FPB/CFGM/CFGS)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: alumnos (número de expediente único, grupo de FP)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: tareas técnicas (código T01, T02..., nombre, descripción,
--       tarea siguiente recomendada -> ¡una FK a la propia tabla!)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: intervenciones (regla 2: fecha/hora, elemento escaneado,
--       tarea, alumno, observaciones)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: componentes de repuesto (regla 3: doble origen y destino)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: residuos RAEE (regla 4)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO: artículos del mercadillo solidario (regla 4)
-- ---------------------------------------------------------------------
