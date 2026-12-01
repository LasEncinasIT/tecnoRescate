# Guía docente

## Planteamiento

En DAM1, al terminar la primera evaluación, el alumnado sabe:

- HTML estático;
- Java estructurado (variables, condicionales, bucles y arrays), sin orientación a objetos;
- DDL de MySQL, sin consultas.

El esqueleto cubre todo lo demás:

- **El acceso a datos es genérico.** La API lee `INFORMATION_SCHEMA` y genera el CRUD de cualquier
  tabla. El diseño DDL del alumnado *es* la aplicación: un mal diseño se nota al usarla.
- **Las reglas Java no usan objetos.** Cada registro llega como dos `String[]` paralelos
  (`columnas` y `valores`). Se descubren por nombre: tabla `x_y` → clase `reglas.ReglasXY`.
- **El frontend es declarativo.** El HTML con atributos `data-*` basta para tener formularios,
  listados, edición, borrado, desplegables por FK o ENUM, filtros y contadores.
- **Los errores son legibles.** Los fallos de MySQL (NOT NULL, UNIQUE, FK, CHECK, ENUM) y las
  excepciones del código del alumnado llegan a la página en castellano.

## Propuesta de organización

**Equipos de 2 o 3 personas**, formados en la primera sesión. Cada equipo puede encargarse de un bloque, o todos los equipos
pueden hacer la aplicación completa:

| Bloque | Tablas |
|---|---|
| Recepción | `donante` (ejemplo), `equipo` |
| Taller | `grupo_fp`, `alumno`, `tarea`, `intervencion` |
| Repuestos | `componente` |
| Salida | `raee`, `articulo` |

**Rotación de capas.** En cada iteración se reparten el DDL, el Java y el HTML, y luego rotan.
Así todos pasan por las tres capas.

**Nombres fijos y pruebas.** Los nombres de tablas, columnas y páginas son fijos (comentarios de
`sql/01_esquema.sql`). El alumnado tiene pruebas visibles en `src/test/java/visible`; la corrección
usa además una batería oculta que no está en el repositorio.

**Iteraciones** de una o dos sesiones, cada una con una entidad completa (DDL, reglas y HTML):

1. Puesta en marcha (IntelliJ y MySQL) y análisis del ejemplo `donante`. Ejercicio con `Util`.
2. `equipo` (FK a donante, ENUM, `DATETIME DEFAULT`).
3. `grupo_fp` y `alumno` (PK natural frente a `AUTO_INCREMENT`, `UNIQUE`).
4. `tarea` (FK reflexiva: tarea siguiente).
5. `intervencion` (regla 2; varias FK; página de historial con `data-donde`).
6. `componente` (regla 3: doble origen con `CHECK` y validación Java).
7. `raee` y `articulo` (regla 4: exclusión entre tablas, que solo puede validarse en Java).
8. Integración, datos de prueba y presentación.

## Puntos didácticos que surgen solos

- **Qué restricción va en la base de datos y cuál en la aplicación.** Los `CHECK` de una fila van
  en el DDL; las reglas entre tablas van en Java. MySQL, además, no permite `CHECK` sobre columnas
  `AUTO_INCREMENT`.
- **Orden de creación y borrado** de las tablas por culpa de las FK.
- **`ENUM` frente a tabla auxiliar.**
- **Clave natural (QR) frente a clave sustituta.**
- **Validar en tres sitios:** `required` en el HTML, `NOT NULL`/`CHECK` en MySQL y el Java. ¿Por
  qué no basta con el HTML? Porque se puede llamar a la API directamente.

## Evolución a lo largo del curso

El esqueleto no se tira: cada capa se puede ir "abriendo" según avance el temario.

- **DML y consultas.** Escribir consultas propias, como el historial de un equipo o los equipos
  pendientes de triaje, y exponerlas como endpoints nuevos en `App.java`.
- **Orientación a objetos.** Sustituir los `String[]` por clases `Equipo`, `Donante`… y crear DAOs.
- **JavaScript.** Ampliar `app.js` o escribir páginas propias con `fetch`.

## Ejecución sin IntelliJ

`mvn compile exec:java`. Requiere JDK 17 o superior y Maven. Los HTML se sirven desde
`src/main/resources/public` sin necesidad de recompilar.
