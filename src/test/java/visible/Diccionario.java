package visible;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nombres fijos de tablas, columnas y páginas (los mismos que en sql/01_esquema.sql).
 * Parte del esqueleto: no hace falta tocarla.
 */
final class Diccionario {

    private Diccionario() {
    }

    /** Columnas de cada tabla, en el orden de sql/01_esquema.sql. */
    static final Map<String, List<String>> COLUMNAS = new LinkedHashMap<>();
    /** Campos que el formulario de cada tabla tiene que incluir (obligatorios y sin valor por defecto). */
    static final Map<String, List<String>> REQUERIDAS = new LinkedHashMap<>();
    /** Página HTML de cada tabla. */
    static final Map<String, String> PAGINAS = new LinkedHashMap<>();

    static {
        COLUMNAS.put("donante", List.of("id_donante", "nombre", "apellidos", "correo", "rol", "curso"));
        COLUMNAS.put("equipo", List.of("codigo_qr", "tipo", "marca", "modelo", "fecha_entrada", "id_donante"));
        COLUMNAS.put("grupo_fp", List.of("id_grupo", "nombre", "nivel"));
        COLUMNAS.put("alumno", List.of("id_alumno", "expediente", "nombre", "apellidos", "id_grupo"));
        COLUMNAS.put("tarea", List.of("id_tarea", "nombre", "descripcion", "id_tarea_siguiente"));
        COLUMNAS.put("intervencion", List.of("id_intervencion", "fecha_hora", "codigo_qr", "codigo_qr_componente",
                "id_tarea", "id_alumno", "observaciones"));
        COLUMNAS.put("componente", List.of("codigo_qr", "descripcion", "id_donante", "codigo_qr_origen",
                "codigo_qr_destino", "estado"));
        COLUMNAS.put("raee", List.of("id_raee", "codigo_qr", "peso_kg", "fecha_salida"));
        COLUMNAS.put("articulo", List.of("id_articulo", "codigo_qr", "precio", "estado", "fecha_venta"));

        REQUERIDAS.put("donante", List.of("nombre", "apellidos", "correo", "rol"));
        REQUERIDAS.put("equipo", List.of("codigo_qr", "tipo", "id_donante"));
        REQUERIDAS.put("grupo_fp", List.of("id_grupo", "nombre", "nivel"));
        REQUERIDAS.put("alumno", List.of("expediente", "nombre", "apellidos", "id_grupo"));
        REQUERIDAS.put("tarea", List.of("id_tarea", "nombre"));
        REQUERIDAS.put("intervencion", List.of("codigo_qr", "id_tarea", "id_alumno"));
        REQUERIDAS.put("componente", List.of("codigo_qr", "descripcion"));
        REQUERIDAS.put("raee", List.of("codigo_qr", "peso_kg", "fecha_salida"));
        REQUERIDAS.put("articulo", List.of("codigo_qr", "precio"));

        PAGINAS.put("donante", "donantes.html");
        PAGINAS.put("equipo", "equipos.html");
        PAGINAS.put("grupo_fp", "grupos.html");
        PAGINAS.put("alumno", "alumnos.html");
        PAGINAS.put("tarea", "tareas.html");
        PAGINAS.put("intervencion", "intervenciones.html");
        PAGINAS.put("componente", "componentes.html");
        PAGINAS.put("raee", "raee.html");
        PAGINAS.put("articulo", "articulos.html");
    }

    /**
     * Crea un registro como los que recibe validar(...): todas las columnas de la tabla,
     * con "" en las que no se indican. Uso: fila("equipo", "codigo_qr", "QR-EQ-001", "tipo", "Torre")
     */
    static String[][] fila(String tabla, String... columnaValor) {
        List<String> columnas = COLUMNAS.get(tabla);
        String[] cols = columnas.toArray(new String[0]);
        String[] vals = new String[cols.length];
        for (int i = 0; i < vals.length; i++) {
            vals[i] = "";
        }
        for (int i = 0; i < columnaValor.length; i += 2) {
            int pos = columnas.indexOf(columnaValor[i]);
            if (pos < 0) {
                throw new IllegalArgumentException("La tabla " + tabla + " no tiene la columna " + columnaValor[i]);
            }
            vals[pos] = columnaValor[i + 1];
        }
        return new String[][]{cols, vals};
    }

    /** Valor de una columna en un registro creado con fila(...). */
    static String valor(String[][] registro, String columna) {
        for (int i = 0; i < registro[0].length; i++) {
            if (registro[0][i].equals(columna)) {
                return registro[1][i];
            }
        }
        return null;
    }
}
