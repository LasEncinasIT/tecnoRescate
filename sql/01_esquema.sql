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
--
-- NOMBRES DE COLUMNA FIJOS
--   Los nombres de columna de cada TODO son obligatorios: las pruebas
--   automáticas (mvn test) y la corrección los usan. El tipo exacto
--   (VARCHAR(50) o VARCHAR(60)...) lo decidís vosotros, salvo cuando se
--   indica. Podéis añadir columnas propias si admiten NULL o tienen DEFAULT.
-- =====================================================================
USE tecnorescate;
SET NAMES utf8mb4; -- para que las tildes y la ñ se guarden bien

-- ---------------------------------------------------------------------
-- EMPEZAR DE CERO: borra las tablas antes de volver a crearlas.
--   Así podéis ejecutar este script ENTERO (rayo de Workbench) las veces
--   que queráis, también si la última vez falló a medias.
--   Ojo: se pierden los datos. Después, ejecutad otra vez 02_datos_prueba.sql.
--   El orden importa: primero las tablas que apuntan a otras con una
--   FOREIGN KEY, y al final las tablas a las que apuntan.
--   No escribáis aquí DROP DATABASE ni CREATE DATABASE.
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS articulo;
DROP TABLE IF EXISTS raee;
DROP TABLE IF EXISTS intervencion;
DROP TABLE IF EXISTS componente;
DROP TABLE IF EXISTS alumno;
DROP TABLE IF EXISTS grupo_fp;
DROP TABLE IF EXISTS tarea;
DROP TABLE IF EXISTS equipo;
DROP TABLE IF EXISTS donante;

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
-- TODO (Entrega 1): equipo — equipos informáticos donados
--   codigo_qr      PK, texto (QR-EQ-001...)
--   tipo           ENUM('Torre','Portátil','Monitor','Teclado/Ratón','Componente','Otros'), obligatorio
--   marca          texto, opcional
--   modelo         texto, opcional
--   fecha_entrada  DATETIME, obligatoria, DEFAULT CURRENT_TIMESTAMP
--   id_donante     INT, obligatorio, FK -> donante (mismo tipo que donante.id_donante)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 1): grupo_fp — grupos de FP
--   id_grupo  PK, texto (GB1, SMR1, ASIR1, DAM1...)
--   nombre    texto, obligatorio
--   nivel     ENUM('FPB','CFGM','CFGS'), obligatorio
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 1): alumno
--   id_alumno   PK, INT AUTO_INCREMENT
--   expediente  texto, obligatorio y ÚNICO
--   nombre      texto, obligatorio
--   apellidos   texto, obligatorio
--   id_grupo    obligatorio, FK -> grupo_fp (mismo tipo que grupo_fp.id_grupo)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 1): tarea — catálogo de tareas técnicas
--   id_tarea            PK, texto (T01, T02...)
--   nombre              texto, obligatorio y ÚNICO (una de ellas: 'Triaje')
--   descripcion         texto, opcional
--   id_tarea_siguiente  opcional, FK -> tarea (¡FK a la propia tabla!; mismo tipo que id_tarea)
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 1): intervencion — historial de trabajo sobre cada equipo
--   id_intervencion       PK, INT AUTO_INCREMENT
--   fecha_hora            DATETIME, obligatoria, DEFAULT CURRENT_TIMESTAMP
--   codigo_qr             opcional, FK -> equipo (mismo tipo que equipo.codigo_qr)
--   codigo_qr_componente  opcional, VARCHAR del mismo tamaño que equipo.codigo_qr
--                         (sin FK por ahora: la tabla componente aún no
--                         existe; la FK se añade en la Entrega 2)
--   id_tarea              obligatorio, FK -> tarea
--   id_alumno             obligatorio, FK -> alumno
--   observaciones         texto, opcional
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 2): componente — piezas de repuesto (regla 3)
--   codigo_qr         PK, texto (QR-CMP-001...)
--   descripcion       texto, obligatoria
--   id_donante        opcional, FK -> donante        (donación directa)
--   codigo_qr_origen  opcional, FK -> equipo         (despiece)
--   codigo_qr_destino opcional, FK -> equipo         (dónde se ha montado)
--   estado            ENUM('Disponible','Usado'), obligatorio, DEFAULT 'Disponible'
--   CHECK: exactamente uno de id_donante y codigo_qr_origen tiene valor
--
--   Después, añadid la FK de intervencion.codigo_qr_componente -> componente
--   con un ALTER TABLE al final del script. Las dos cosas están explicadas,
--   con ejemplos, en la página «2i. Paso a paso: CHECK y la FK que llega tarde».
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 2): raee — equipos enviados a reciclaje (regla 4)
--   id_raee       PK, INT AUTO_INCREMENT
--   codigo_qr     obligatorio y ÚNICO, FK -> equipo
--   peso_kg       DECIMAL(6,2), obligatorio, CHECK mayor que 0
--                 (sin el (6,2), MySQL no guarda decimales: 7.5 pasaría a 8)
--   fecha_salida  DATE, obligatoria
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- TODO (Entrega 2): articulo — mercadillo solidario (regla 4)
--   id_articulo  PK, INT AUTO_INCREMENT
--   codigo_qr    obligatorio y ÚNICO, FK -> equipo
--   precio       DECIMAL(5,2), obligatorio, CHECK entre 0 y 50 (ambos incluidos)
--   estado       ENUM('Disponible','Reservado','Vendido'), obligatorio, DEFAULT 'Disponible'
--   fecha_venta  DATE, opcional
-- ---------------------------------------------------------------------
