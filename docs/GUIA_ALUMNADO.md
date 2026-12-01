# Guía del alumnado

Cada tabla (entidad) pasa por tres capas: DDL, reglas Java y página HTML. El calendario va por
módulos (en Bases de Datos hacéis el DDL; en Programación, el Java; en Lenguajes de Marcas, las
páginas), pero cada entidad tiene que acabar con sus tres capas hechas. Empezad mirando el
ejemplo resuelto de **donante**. Las reglas de cada tabla están en el enunciado del aula virtual
y en los comentarios de cada plantilla.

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
- **Relaciones con `FOREIGN KEY`.** Así los desplegables se rellenan solos. La columna FK tiene
  el mismo tipo que la clave a la que apunta (`INT`, o el mismo `VARCHAR`).
- **Restricciones de verdad:** `NOT NULL`, `UNIQUE`, `ENUM(...)`, `CHECK (...)`,
  `DEFAULT CURRENT_TIMESTAMP`. Si un dato no las cumple, la página muestra el error de MySQL.
  Comprobad que cada restricción salta cuando debe.
- **Números con decimales:** `DECIMAL(6,2)` (6 cifras, 2 decimales). Un `DECIMAL` sin paréntesis
  no guarda decimales.
- **`CHECK`:** como un `if`, con `AND`, `OR` y paréntesis; para un campo vacío, `IS NULL` o
  `IS NOT NULL`, nunca `= NULL`. Ejemplo: `CHECK (precio >= 0 AND precio <= 50)`.
- **Una FK a una tabla que se crea más abajo** (la de `intervencion` a `componente`) se añade al
  final del script: `ALTER TABLE intervencion ADD FOREIGN KEY (codigo_qr_componente) REFERENCES componente(codigo_qr);`

Si os equivocáis en una tabla, corregid el `CREATE TABLE` y volved a ejecutar
`sql/01_esquema.sql` **entero**: empieza con un `DROP TABLE IF EXISTS` de cada tabla, en el orden
correcto, así que funciona aunque la última vez fallara a medias. Se pierden los datos: después,
ejecutad otra vez `sql/02_datos_prueba.sql`. Si añadís una tabla nueva, añadid también su
`DROP TABLE IF EXISTS` en ese bloque, antes de las tablas a las que apunta.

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
| `Util.esDecimal(texto)` | Saber si un texto es un número, con o sin decimales (`7.5`, `7,5`) |
| `Util.aNumero(texto)` | Convertir ese texto en un `double` para compararlo (`Util.aNumero(precio) > 50`) |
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

Algunas reglas van **en los dos sitios a propósito**: si una regla aparece en el `TODO` del SQL y
también en la plantilla Java (el precio, el peso, el origen de un componente), programadla en
ambos. Así la aplicación da un mensaje claro y la base de datos queda protegida aunque alguien se
salte la aplicación.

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

Cosas que comprueban las pruebas:

- Cada `name` del formulario y cada nombre de `data-columnas` es una columna real de la tabla.
- El formulario incluye los campos obligatorios (el mensaje de la prueba dice cuáles faltan).
- El menú `<nav>` es **idéntico en todas las páginas** y enlaza a estas nueve, también a la propia:
  `donantes.html`, `equipos.html`, `grupos.html`, `alumnos.html`, `tareas.html`,
  `intervenciones.html`, `componentes.html`, `raee.html` y `articulos.html`. `historial.html` no
  hace falta: se llega desde el listado de equipos. Lo más fácil: escribid el menú completo el
  primer día y copiadlo en todas.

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
(con MySQL arrancado) las columnas y claves de vuestras tablas (`DdlTest`). `DdlTest` mira las
tablas que hay **ahora** en MySQL: ejecutad antes `sql/01_esquema.sql` entero. La corrección usa
estas y otras parecidas.

- En IntelliJ: arriba a la derecha, elegid **Pruebas Entrega 1** (o **Pruebas Entrega 2**) y
  pulsad ▶. Es lo mismo que `mvn test -Dgroups=entrega1`. Todas: `mvn test`.
- También podéis pulsar ▶ junto a una clase o a una prueba.
- Las de lo que aún no habéis hecho saldrán en rojo: es normal.
- Una prueba en gris o amarillo (*ignored*, *skipped*) **no ha pasado**: no se ha ejecutado
  porque MySQL no responde. Arrancad MySQL y repetid.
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
- [ ] Sus pruebas de `mvn test` en verde (y ninguna en gris por tener MySQL parado).

## Qué se entrega

Un único ZIP del proyecto, sin la carpeta `target`:

1. Cerrad la aplicación en IntelliJ (■).
2. Borrad la carpeta `target` (si existe) y `config.local.properties` (si lo creasteis: lleva
   vuestra contraseña de MySQL).
3. En el Explorador de Windows, botón derecho sobre la carpeta que contiene `pom.xml` →
   **Comprimir en archivo ZIP** (en Windows 10: **Enviar a → Carpeta comprimida**).
4. Abrid el ZIP y comprobad que dentro están `pom.xml`, `sql` y `src`.
