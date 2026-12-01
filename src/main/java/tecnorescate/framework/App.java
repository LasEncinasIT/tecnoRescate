package tecnorescate.framework;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * Punto de arranque de TecnoRescate.
 *
 * Ejecuta esta clase desde IntelliJ (boton verde) y abre http://localhost:7070
 *
 * API REST generica (para cualquier tabla de la base de datos):
 *   GET    /api/{tabla}            lista registros (admite filtros: ?columna=valor)
 *   GET    /api/{tabla}/{id}       un registro por su clave primaria
 *   POST   /api/{tabla}            alta   (cuerpo JSON: {"columna": "valor", ...})
 *   PUT    /api/{tabla}/{id}       modificacion
 *   DELETE /api/{tabla}/{id}       baja
 *   GET    /api/_meta              lista de tablas
 *   GET    /api/_meta/{tabla}      estructura de una tabla (columnas, tipos, FK, ENUM...)
 *
 * (Parte del esqueleto: el alumnado no necesita modificar este fichero.)
 */
public class App {

    public static void main(String[] args) {
        Properties config = cargarConfiguracion();
        Db.url = config.getProperty("db.url");
        Db.usuario = config.getProperty("db.usuario");
        Db.password = config.getProperty("db.password");
        int puerto = Integer.parseInt(config.getProperty("servidor.puerto", "7070"));

        comprobarConexion();

        // Si existe la carpeta del codigo fuente, se sirven los HTML desde ahi:
        // asi los cambios en el HTML se ven al recargar el navegador, sin reiniciar.
        Path carpetaWeb = Path.of("src/main/resources/public");
        Javalin app = Javalin.create(cfg -> {
            cfg.showJavalinBanner = false;
            if (Files.isDirectory(carpetaWeb)) {
                cfg.staticFiles.add(carpetaWeb.toAbsolutePath().toString(), Location.EXTERNAL);
            } else {
                cfg.staticFiles.add("/public", Location.CLASSPATH);
            }
        });

        app.get("/api/_meta", ctx -> ctx.json(Db.tablas()));
        app.get("/api/_meta/{tabla}", ctx -> ctx.json(Db.describir(ctx.pathParam("tabla"))));

        app.get("/api/{tabla}", ctx -> {
            Db.Tabla t = Db.describir(ctx.pathParam("tabla"));
            Map<String, String> filtros = new LinkedHashMap<>();
            ctx.queryParamMap().forEach((k, v) -> filtros.put(k, v.get(0)));
            ctx.json(Db.listar(t, filtros));
        });

        app.get("/api/{tabla}/{id}", ctx -> {
            Db.Tabla t = Db.describir(ctx.pathParam("tabla"));
            ctx.json(Db.obtener(t, ctx.pathParam("id")));
        });

        app.post("/api/{tabla}", ctx -> {
            Db.Tabla t = Db.describir(ctx.pathParam("tabla"));
            Map<String, String> datos = Reglas.validar(t, Map.of(), leerCuerpo(ctx));
            ctx.status(201).json(Db.insertar(t, datos));
        });

        app.put("/api/{tabla}/{id}", ctx -> {
            Db.Tabla t = Db.describir(ctx.pathParam("tabla"));
            String id = ctx.pathParam("id");
            Map<String, String> datos = Reglas.validar(t, Db.obtener(t, id), leerCuerpo(ctx));
            ctx.json(Db.actualizar(t, id, datos));
        });

        app.delete("/api/{tabla}/{id}", ctx -> {
            Db.Tabla t = Db.describir(ctx.pathParam("tabla"));
            String id = ctx.pathParam("id");
            Reglas.validarBorrado(t, id);
            Db.borrar(t, id);
            ctx.status(204);
        });

        app.exception(ErrorApi.class, (e, ctx) -> ctx.status(e.getEstado()).json(Map.of("error", e.getMessage())));
        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", "Error inesperado en el servidor: " + e));
        });

        app.start(puerto);
        System.out.println();
        System.out.println("==============================================");
        System.out.println("  TecnoRescate arrancado");
        System.out.println("  Abre en el navegador: http://localhost:" + puerto);
        System.out.println("==============================================");
    }

    /** Convierte el JSON recibido en un mapa columna -> valor (todo como texto). */
    private static Map<String, String> leerCuerpo(Context ctx) {
        Map<String, String> datos = new LinkedHashMap<>();
        if (ctx.body().isBlank()) {
            return datos;
        }
        Map<?, ?> json;
        try {
            json = ctx.bodyAsClass(Map.class);
        } catch (Exception e) {
            throw new ErrorApi(400, "El cuerpo de la peticion no es un JSON valido.");
        }
        json.forEach((k, v) -> datos.put(String.valueOf(k), v == null ? "" : String.valueOf(v)));
        return datos;
    }

    private static Properties cargarConfiguracion() {
        Properties p = new Properties();
        for (String fichero : new String[]{"config.properties", "config.local.properties"}) {
            if (Files.exists(Path.of(fichero))) {
                try (FileInputStream in = new FileInputStream(fichero)) {
                    p.load(in);
                } catch (IOException e) {
                    throw new IllegalStateException("No se puede leer " + fichero, e);
                }
            }
        }
        if (p.getProperty("db.url") == null) {
            throw new IllegalStateException("No se encuentra config.properties. "
                    + "En IntelliJ, el 'Working directory' debe ser la carpeta del proyecto.");
        }
        return p;
    }

    private static void comprobarConexion() {
        try (Connection ignored = Db.conectar()) {
            System.out.println("Conexion con MySQL correcta. Tablas encontradas: " + Db.tablas());
        } catch (SQLException e) {
            System.err.println();
            System.err.println("*** No se ha podido conectar con MySQL ***");
            System.err.println(Db.traducir(e).getMessage());
            System.err.println("Revisa que MySQL esta arrancado y los datos de config.properties.");
            System.exit(1);
        }
    }
}
