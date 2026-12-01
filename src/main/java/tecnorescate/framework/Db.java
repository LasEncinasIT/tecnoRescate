package tecnorescate.framework;

import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Acceso generico a MySQL.
 *
 * Lee la estructura de las tablas desde INFORMATION_SCHEMA y genera
 * automaticamente las sentencias SELECT / INSERT / UPDATE / DELETE.
 * Asi, cualquier tabla que el alumnado cree con DDL queda disponible en la API REST.
 *
 * Todos los valores viajan como String para que encajen con el modelo
 * de "arrays de String" que usa el alumnado en el paquete reglas.
 *
 * (Parte del esqueleto: el alumnado no necesita modificar este fichero.)
 */
public final class Db {

    static String url;
    static String usuario;
    static String password;

    private Db() {
    }

    /** Descripcion de una columna obtenida de INFORMATION_SCHEMA. */
    public record Columna(String nombre, String tipo, String tipoCompleto, boolean admiteNulo,
                          boolean esClave, boolean autoIncremento, boolean tieneDefecto,
                          List<String> valoresEnum, String referenciaTabla, String referenciaColumna) {
    }

    /** Descripcion de una tabla: nombre real, columnas y clave primaria (si es de una sola columna). */
    public record Tabla(String nombre, List<Columna> columnas, String clavePrimaria) {

        public Columna columna(String nombre) {
            for (Columna c : columnas) {
                if (c.nombre().equalsIgnoreCase(nombre)) {
                    return c;
                }
            }
            return null;
        }

        String clavePrimariaObligatoria() {
            if (clavePrimaria == null) {
                throw new ErrorApi(400, "La tabla '" + nombre + "' necesita una clave primaria de una sola columna"
                        + " para poder consultar, modificar o borrar un registro concreto.");
            }
            return clavePrimaria;
        }
    }

    static Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    // ------------------------------------------------------------------
    // Estructura (metadatos)
    // ------------------------------------------------------------------

    public static List<String> tablas() {
        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE' ORDER BY TABLE_NAME";
        List<String> resultado = new ArrayList<>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw traducir(e);
        }
        return resultado;
    }

    /** Devuelve la estructura de una tabla o un error 404 si no existe. */
    public static Tabla describir(String tabla) {
        String nombreReal = null;
        for (String t : tablas()) {
            if (t.equalsIgnoreCase(tabla)) {
                nombreReal = t;
            }
        }
        if (nombreReal == null) {
            throw new ErrorApi(404, "No existe la tabla '" + tabla + "' en la base de datos. "
                    + "Revisa tu DDL o el atributo data-tabla del HTML.");
        }

        Map<String, String[]> referencias = new HashMap<>();
        String sqlFk = "SELECT COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME "
                + "FROM information_schema.KEY_COLUMN_USAGE "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND REFERENCED_TABLE_NAME IS NOT NULL";
        String sqlCol = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY, EXTRA, COLUMN_DEFAULT "
                + "FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? "
                + "ORDER BY ORDINAL_POSITION";
        List<Columna> columnas = new ArrayList<>();
        try (Connection con = conectar()) {
            try (PreparedStatement ps = con.prepareStatement(sqlFk)) {
                ps.setString(1, nombreReal);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        referencias.put(rs.getString(1), new String[]{rs.getString(2), rs.getString(3)});
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlCol)) {
                ps.setString(1, nombreReal);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String nombre = rs.getString("COLUMN_NAME");
                        String tipoCompleto = rs.getString("COLUMN_TYPE");
                        String extra = rs.getString("EXTRA");
                        String[] ref = referencias.get(nombre);
                        columnas.add(new Columna(
                                nombre,
                                rs.getString("DATA_TYPE").toLowerCase(),
                                tipoCompleto,
                                "YES".equals(rs.getString("IS_NULLABLE")),
                                "PRI".equals(rs.getString("COLUMN_KEY")),
                                extra != null && extra.toLowerCase().contains("auto_increment"),
                                rs.getString("COLUMN_DEFAULT") != null
                                        || (extra != null && extra.toUpperCase().contains("DEFAULT_GENERATED")),
                                valoresEnum(tipoCompleto),
                                ref == null ? null : ref[0],
                                ref == null ? null : ref[1]));
                    }
                }
            }
        } catch (SQLException e) {
            throw traducir(e);
        }

        String clave = null;
        int clavesEncontradas = 0;
        for (Columna c : columnas) {
            if (c.esClave()) {
                clave = c.nombre();
                clavesEncontradas++;
            }
        }
        return new Tabla(nombreReal, columnas, clavesEncontradas == 1 ? clave : null);
    }

    private static List<String> valoresEnum(String tipoCompleto) {
        List<String> valores = new ArrayList<>();
        String t = tipoCompleto == null ? "" : tipoCompleto.trim();
        if (t.toLowerCase().startsWith("enum(") || t.toLowerCase().startsWith("set(")) {
            Matcher m = Pattern.compile("'((?:[^']|'')*)'").matcher(t);
            while (m.find()) {
                valores.add(m.group(1).replace("''", "'"));
            }
        }
        return valores;
    }

    // ------------------------------------------------------------------
    // CRUD generico
    // ------------------------------------------------------------------

    /** SELECT * con filtros opcionales de igualdad (columna = valor). */
    public static List<Map<String, String>> listar(Tabla t, Map<String, String> filtros) {
        StringBuilder sql = new StringBuilder("SELECT * FROM `" + t.nombre() + "`");
        List<String> parametros = new ArrayList<>();
        String union = " WHERE ";
        for (Map.Entry<String, String> f : filtros.entrySet()) {
            Columna c = t.columna(f.getKey());
            if (c == null) {
                throw new ErrorApi(400, "La tabla '" + t.nombre() + "' no tiene la columna '" + f.getKey() + "'");
            }
            sql.append(union).append('`').append(c.nombre()).append("` = ?");
            parametros.add(f.getValue());
            union = " AND ";
        }
        if (t.clavePrimaria() != null) {
            sql.append(" ORDER BY `").append(t.clavePrimaria()).append('`');
        }
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            return leerFilas(ps);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    public static Map<String, String> obtener(Tabla t, String id) {
        String clave = t.clavePrimariaObligatoria();
        String sql = "SELECT * FROM `" + t.nombre() + "` WHERE `" + clave + "` = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            List<Map<String, String>> filas = leerFilas(ps);
            if (filas.isEmpty()) {
                throw new ErrorApi(404, "No existe ningun registro en '" + t.nombre() + "' con "
                        + clave + " = " + id);
            }
            return filas.get(0);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    /** INSERT con las columnas recibidas. Devuelve el registro ya guardado. */
    public static Map<String, String> insertar(Tabla t, Map<String, String> datos) {
        List<String> columnas = new ArrayList<>();
        List<String> valores = new ArrayList<>();
        for (Columna c : t.columnas()) {
            if (!datos.containsKey(c.nombre())) {
                continue;
            }
            String valor = normalizar(c, datos.get(c.nombre()));
            if (valor == null && (c.autoIncremento() || c.tieneDefecto())) {
                continue; // deja que MySQL ponga el AUTO_INCREMENT o el DEFAULT
            }
            columnas.add(c.nombre());
            valores.add(valor);
        }

        StringBuilder sql = new StringBuilder("INSERT INTO `" + t.nombre() + "` ");
        if (columnas.isEmpty()) {
            sql.append("() VALUES ()");
        } else {
            sql.append("(`").append(String.join("`, `", columnas)).append("`) VALUES (")
                    .append(String.join(", ", Collections.nCopies(columnas.size(), "?"))).append(')');
        }

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, valores);
            ps.executeUpdate();
            String id = null;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getString(1);
                }
            }
            if (t.clavePrimaria() == null) {
                return new LinkedHashMap<>(datos);
            }
            if (id == null) {
                id = datos.get(t.clavePrimaria());
            }
            return obtener(t, id);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    /** UPDATE de las columnas recibidas (nunca cambia la clave primaria). */
    public static Map<String, String> actualizar(Tabla t, String id, Map<String, String> datos) {
        String clave = t.clavePrimariaObligatoria();
        obtener(t, id); // 404 si no existe
        List<String> asignaciones = new ArrayList<>();
        List<String> valores = new ArrayList<>();
        for (Columna c : t.columnas()) {
            if (c.nombre().equals(clave) || !datos.containsKey(c.nombre())) {
                continue;
            }
            asignaciones.add("`" + c.nombre() + "` = ?");
            valores.add(normalizar(c, datos.get(c.nombre())));
        }
        if (asignaciones.isEmpty()) {
            return obtener(t, id);
        }
        String sql = "UPDATE `" + t.nombre() + "` SET " + String.join(", ", asignaciones)
                + " WHERE `" + clave + "` = ?";
        valores.add(id);
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, valores);
            ps.executeUpdate();
            return obtener(t, id);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    public static void borrar(Tabla t, String id) {
        String clave = t.clavePrimariaObligatoria();
        obtener(t, id); // 404 si no existe
        String sql = "DELETE FROM `" + t.nombre() + "` WHERE `" + clave + "` = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ------------------------------------------------------------------
    // Utilidades internas
    // ------------------------------------------------------------------

    /** Cadena vacia = NULL. Ajusta el formato de fechas que envia el navegador (2026-01-31T10:30). */
    private static String normalizar(Columna c, String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        if ((c.tipo().equals("datetime") || c.tipo().equals("timestamp")) && valor.contains("T")) {
            return valor.replace('T', ' ');
        }
        return valor;
    }

    private static void asignar(PreparedStatement ps, List<String> valores) throws SQLException {
        for (int i = 0; i < valores.size(); i++) {
            if (valores.get(i) == null) {
                ps.setNull(i + 1, Types.NULL);
            } else {
                ps.setString(i + 1, valores.get(i));
            }
        }
    }

    private static List<Map<String, String>> leerFilas(PreparedStatement ps) throws SQLException {
        List<Map<String, String>> filas = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, String> fila = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    fila.put(md.getColumnLabel(i), rs.getString(i));
                }
                filas.add(fila);
            }
        }
        return filas;
    }

    /** Convierte los errores de MySQL mas habituales en mensajes en castellano. */
    static ErrorApi traducir(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        String columna = buscar(m, "(?:column|Column|Field) '([^']+)'");
        String texto = switch (e.getErrorCode()) {
            case 1048 -> "El campo '" + columna + "' es obligatorio (NOT NULL).";
            case 1364 -> "El campo '" + columna + "' es obligatorio y no tiene valor por defecto.";
            case 1062 -> "Valor duplicado " + buscar(m, "entry ('[^']*')")
                    + ": ya existe un registro con ese valor en un campo UNIQUE o PRIMARY KEY ("
                    + buscar(m, "for key '([^']+)'") + ").";
            case 1452 -> "El valor indicado en '" + buscar(m, "FOREIGN KEY \\(`([^`]+)`\\)")
                    + "' no existe en la tabla '" + buscar(m, "REFERENCES `([^`]+)`") + "' (FOREIGN KEY).";
            case 1451 -> "No se puede borrar o modificar: hay registros en la tabla '"
                    + buscar(m, "fails \\(`[^`]+`\\.`([^`]+)`") + "' que dependen de este (FOREIGN KEY).";
            case 3819 -> "No se cumple la restriccion CHECK '" + buscar(m, "constraint '([^']+)'") + "'.";
            case 1265, 1366, 1292 -> "Valor no valido para el campo '" + columna + "' (revisa el tipo o los valores del ENUM).";
            case 1406 -> "El valor del campo '" + columna + "' es demasiado largo.";
            case 1264 -> "El valor del campo '" + columna + "' esta fuera de rango.";
            case 1045 -> "MySQL rechaza el usuario o la contrasena de config.properties.";
            case 1049 -> "La base de datos indicada en config.properties no existe. Ejecuta sql/00_crear_base_de_datos.sql.";
            case 0 -> "No se puede conectar con MySQL. Comprueba que el servidor esta arrancado y config.properties.";
            default -> "Error de MySQL " + e.getErrorCode() + ".";
        };
        return new ErrorApi(e.getErrorCode() == 0 ? 500 : 400, texto + " [MySQL: " + m + "]");
    }

    private static String buscar(String texto, String regex) {
        Matcher m = Pattern.compile(regex).matcher(texto);
        return m.find() ? m.group(1) : "?";
    }
}
