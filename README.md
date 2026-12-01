# ♻️ TecnoRescate

Aplicación web para gestionar la **trazabilidad de los dispositivos informáticos donados** al
proyecto de economía circular del centro: recepción con QR, triaje, reparación, borrado seguro,
repuestos, reciclaje RAEE y mercadillo solidario.

Proyecto de 1º de DAM. El esqueleto ya resuelve las partes del stack que todavía no se han visto
en clase, para que el alumnado pueda centrarse en lo que sí sabe hacer:

| Capa | Ya está hecho (no hace falta tocarlo) | Lo hacéis vosotros |
|---|---|---|
| **Base de datos** (MySQL) | Las consultas (`SELECT`, `INSERT`, `UPDATE`, `DELETE`) se generan solas | **El diseño de las tablas (DDL)** en `sql/01_esquema.sql` |
| **Backend** (Java) | Servidor REST y conexión con MySQL (`tecnorescate.framework`) | **Las reglas de negocio** en `src/main/java/reglas/` con arrays, bucles y condicionales |
| **Frontend** (HTML) | `js/app.js` hace la página dinámica | **Las páginas HTML** en `src/main/resources/public/` |

```
Navegador (HTML + app.js)  ──fetch JSON──▶  API REST Java  ──▶  reglas.ReglasXxx.validar(...)  ──▶  MySQL
                                             /api/{tabla}        (vuestro código)                   (vuestro DDL)
```

## Puesta en marcha

### 1. Base de datos

Con MySQL 8 instalado, ejecutad como `root` (MySQL Workbench o consola), en este orden:

1. `sql/00_crear_base_de_datos.sql` crea la base de datos `tecnorescate` y su usuario. Solo una vez.
2. `sql/01_esquema.sql` contiene vuestras tablas. Empieza borrándolas, así que se puede ejecutar
   entero tantas veces como haga falta (se pierden los datos).
3. `sql/02_datos_prueba.sql` añade datos de ejemplo. Opcional al principio; obligatorio en la
   Entrega 2. Ejecutadlo siempre después de `01_esquema.sql`.

Si vuestro MySQL usa otro usuario o contraseña, copiad `config.properties` como
`config.local.properties` y cambiad los datos ahí. Ese fichero no se sube a Git.

### 2. Abrir y arrancar en IntelliJ IDEA

1. **File → Open…** y elegid la carpeta del proyecto. IntelliJ lo reconoce como proyecto Maven y
   descarga las dependencias.
2. Si os lo pide, elegid un **JDK 17 o superior** (File → Project Structure → SDK).
3. Arriba a la derecha aparece la configuración **TecnoRescate**. Pulsad ▶.
4. Abrid **http://localhost:7070** en el navegador.

Los cambios en los **HTML** se ven al recargar el navegador. Los cambios en **Java** necesitan
reiniciar (⟳ o ■ y ▶). Los cambios en el **DDL** se ven al recargar la página.

Para pasar las pruebas, elegid arriba a la derecha **Pruebas Entrega 1** (o **Pruebas Entrega 2**)
y pulsad ▶. Con MySQL arrancado.

Desde terminal también se puede arrancar así: `mvn compile exec:java`

## Estructura

```
sql/                              ← DDL (vuestro)
src/main/java/reglas/             ← reglas de negocio (vuestro)
    Util.java                     ← herramientas para trabajar con los arrays
    ReglasDonante.java            ← EJEMPLO RESUELTO
    ReglasEquipo.java ...         ← plantillas por completar
src/main/java/tecnorescate/framework/   ← esqueleto (no tocar)
src/main/resources/public/        ← páginas web
    donantes.html                 ← EJEMPLO RESUELTO
    equipos.html                  ← a medio hacer
    plantilla.html                ← para copiar al crear páginas nuevas
    explorador.html               ← herramienta para probar vuestro DDL
    js/app.js, css/estilos.css
src/test/java/visible/            ← pruebas automáticas (mvn test -Dgroups=entrega1)
docs/
    GUIA_ALUMNADO.md              ← cómo trabajar en cada capa
```

## API REST

Hay un CRUD automático para cualquier tabla de la base de datos:

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/{tabla}` | Listar. Admite filtros `?columna=valor` |
| GET | `/api/{tabla}/{id}` | Ver un registro por su clave primaria |
| POST | `/api/{tabla}` | Alta, con un JSON `{"columna": "valor"}` |
| PUT | `/api/{tabla}/{id}` | Modificación |
| DELETE | `/api/{tabla}/{id}` | Baja |
| GET | `/api/_meta` y `/api/_meta/{tabla}` | Estructura de las tablas |

Antes de cada alta o modificación se ejecuta `reglas.Reglas<NombreTabla>.validar(...)`, si existe.
Por ejemplo, para la tabla `grupo_fp` se usa `ReglasGrupoFp`.
