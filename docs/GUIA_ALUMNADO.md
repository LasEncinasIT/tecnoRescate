# Guía del alumnado

El trabajo se hace **por entidades, de principio a fin**: para cada tabla hacéis las tres capas
en este orden. Empezad mirando el ejemplo resuelto de **donante**.

## Paso 1. Base de datos (DDL)

Escribid el `CREATE TABLE` en `sql/01_esquema.sql`, ejecutadlo en MySQL y abrid
**http://localhost:7070/explorador.html**. Vuestra tabla aparece ahí con un formulario hecho
automáticamente. Probad a meter datos buenos y malos.

Reglas que tenéis que cumplir:

- **Una sola columna como `PRIMARY KEY`.** Puede ser `INT AUTO_INCREMENT` o un código como el QR.
- **Nombres de tabla y de columna fijos:** `donante`, `equipo`, `grupo_fp`, `alumno`, `tarea`,
  `intervencion`, `componente`, `raee`, `articulo`. Las columnas de cada tabla están en los
  comentarios `TODO` de `sql/01_esquema.sql`: usad esos nombres, porque las pruebas automáticas
  y la corrección los buscan. Podéis añadir columnas propias si admiten `NULL` o tienen `DEFAULT`.
- **Relaciones con `FOREIGN KEY`.** Así los desplegables se rellenan solos.
- **Restricciones de verdad:** `NOT NULL`, `UNIQUE`, `ENUM(...)`, `CHECK (...)`,
  `DEFAULT CURRENT_TIMESTAMP`. Si un dato no las cumple, la página muestra el error de MySQL.
  Comprobad que cada restricción salta cuando debe.

Si os equivocáis en una tabla, usad `ALTER TABLE` o `DROP TABLE` y volvedla a crear. Si otras
tablas dependen de ella, tendréis que borrar antes esas.

## Paso 2. Reglas de negocio (Java)

Abrid `src/main/java/reglas/Reglas<Tabla>.java`. El programa llama a este método **antes de
guardar**:

```java
public static String validar(String[] columnas, String[] valores)
```

- `columnas[i]` es el nombre de una columna y `valores[i]` su valor. Los valores siempre son
  texto, y `""` si el campo está vacío.
- Si devolvéis `null`, el registro se guarda.
- Si devolvéis un texto, **no se guarda** y el texto aparece en rojo en la página.
- Si cambiáis `valores[i]`, se guarda el valor cambiado. Sirve, por ejemplo, para pasar a
  mayúsculas.

Herramientas de `Util`:

| Método | Para qué |
|---|---|
| `Util.valor(columnas, valores, "col")` | Leer el valor de una columna |
| `Util.cambiar(columnas, valores, "col", nuevo)` | Cambiar un valor antes de guardarlo |
| `Util.estaVacio(texto)` | Saber si un texto está vacío |
| `Util.esNumero(texto)` | Saber si un texto solo tiene dígitos |
| `Util.estaEnLista(texto, array)` | Saber si un texto es uno de los del array |
| `Util.existe("tabla", "col", valor)` | Saber si hay algún registro con ese valor |
| `Util.contar("tabla", "col", valor)` | Contar los registros con ese valor |
| `Util.buscar("tabla", "colResultado", "colFiltro", valor)` | Obtener un `String[]` con los valores encontrados |

> **Ejercicio de calentamiento:** leed `Util.valor`, `estaVacio`, `esNumero` y `estaEnLista`.
> Solo usan bucles y `if`. ¿Sabríais escribirlos vosotros?

Recordad:

- Comparad textos con `.equals(...)`, **nunca con `==`**.
- Tras cambiar código Java, **reiniciad la aplicación** (⟳ en IntelliJ).
- Si vuestro código lanza una excepción, por ejemplo `ArrayIndexOutOfBoundsException`, la página
  lo indica y en la consola de IntelliJ veréis la línea exacta.
- `validarBorrado(String id)` es opcional: se llama antes de borrar. Tenéis un ejemplo comentado
  en `ReglasDonante`.

**¿Qué regla va en MySQL y cuál en Java?** Si se puede expresar con una restricción sobre una sola
fila de una tabla, ponedla en el DDL. Ejemplos: el precio debe ser `>= 0`; o hay donante o hay
equipo de origen. Si necesita consultar **otra tabla** o es más compleja, va en Java. Ejemplo: no
se puede vender un equipo que está en RAEE.

## Paso 3. Página web (HTML)

Copiad `plantilla.html` y escribid HTML normal con estos atributos. No hace falta JavaScript.

```html
<form data-tabla="equipo">                        <!-- guarda en la tabla equipo -->
  <input name="codigo_qr">                        <!-- name = nombre EXACTO de la columna -->
  <select name="id_donante" data-texto="nombre,apellidos"></select>  <!-- FK: se rellena solo -->
  <select name="tipo"></select>                   <!-- ENUM: se rellena solo -->
  <input type="datetime-local" name="fecha_entrada">
  <button type="submit">Guardar</button>
</form>

<input data-filtro="equipo" placeholder="Buscar…">
<table data-listado="equipo" data-columnas="codigo_qr,tipo,marca" data-titulos="QR,Tipo,Marca"></table>
```

Los botones **Editar** y **Borrar** de la tabla aparecen solos. **Editar** carga el registro en el
formulario de la misma página.

Más posibilidades:

- **Una página de detalle.** `historial.html?codigo_qr=QR-EQ-001` con
  `<table data-listado="intervencion" data-donde="codigo_qr">` muestra solo las intervenciones de
  ese equipo.
- **Un enlace en cada fila.** `data-enlace="historial.html?codigo_qr={codigo_qr}"` añade un enlace
  "Ver" en cada fila de una tabla.
- **Un contador.** `<span data-contador="equipo"></span>` muestra el número de equipos.

Con un **lector de QR USB** el código se "teclea" solo en el campo que tenga el foco. Usad
`autofocus` en el campo del QR.

## Pruebas automáticas

En `src/test/java/visible` tenéis pruebas que comprueban vuestras reglas, vuestras páginas y
(con MySQL arrancado) parte de vuestras tablas. La corrección usa estas y otras parecidas.

- Solo las de la Entrega 1: `mvn test -Dgroups=entrega1`. Solo las de la Entrega 2:
  `mvn test -Dgroups=entrega2`. Todas: `mvn test`.
- En IntelliJ también podéis pulsar ▶ junto a una clase o a una prueba.
- Las de lo que aún no habéis hecho saldrán en rojo: es normal.
- Cada prueba en rojo dice qué falta. Leed el mensaje antes de tocar el código.

Las páginas también tienen nombre fijo: `equipos.html`, `grupos.html`, `alumnos.html`,
`tareas.html`, `intervenciones.html`, `historial.html`, `componentes.html`, `raee.html` y
`articulos.html`.

## Lista de comprobación por entidad

- [ ] `CREATE TABLE` con su PK, sus FK y sus restricciones; probado en el Explorador.
- [ ] Datos de prueba en `sql/02_datos_prueba.sql`, solo con nombres y correos inventados.
- [ ] `Reglas<Tabla>.validar` con las reglas de la plantilla, probadas con datos buenos y malos.
- [ ] Página HTML con formulario y listado (el buscador es opcional), enlazada desde el menú y desde
      `index.html`.
- [ ] Sus pruebas de `mvn test` en verde.
