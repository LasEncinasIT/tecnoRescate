package tecnorescate.framework;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * Busca y ejecuta las reglas de negocio que escribe el alumnado.
 *
 * Para la tabla "articulo_mercadillo" busca la clase reglas.ReglasArticuloMercadillo
 * y, si existe, llama a sus metodos estaticos:
 *
 *   public static String validar(String[] columnas, String[] valores)
 *   public static String validarBorrado(String id)
 *
 * Si devuelven null la operacion continua; si devuelven un texto, se cancela
 * y ese texto se muestra en la pagina como error.
 * Si el alumno modifica valores[i] dentro de validar, se guarda el valor modificado.
 *
 * (Parte del esqueleto: el alumnado no necesita modificar este fichero.)
 */
final class Reglas {

    private Reglas() {
    }

    static String nombreClase(String tabla) {
        StringBuilder sb = new StringBuilder("reglas.Reglas");
        for (String parte : tabla.split("_")) {
            if (!parte.isEmpty()) {
                sb.append(Character.toUpperCase(parte.charAt(0))).append(parte.substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    /**
     * Ejecuta validar(...) sobre el registro completo y devuelve los datos que hay que guardar.
     *
     * @param registroActual  datos que ya hay en la BD (vacio en un alta)
     * @param recibidos       datos que llegan del formulario
     */
    static Map<String, String> validar(Db.Tabla t, Map<String, String> registroActual, Map<String, String> recibidos) {
        List<Db.Columna> cols = t.columnas();
        String[] columnas = new String[cols.size()];
        String[] valores = new String[cols.size()];
        String[] antes = new String[cols.size()];
        for (int i = 0; i < cols.size(); i++) {
            String nombre = cols.get(i).nombre();
            String v = recibidos.containsKey(nombre) ? recibidos.get(nombre) : registroActual.get(nombre);
            columnas[i] = nombre;
            valores[i] = v == null ? "" : v;
            antes[i] = valores[i];
        }

        Object resultado = invocar(t.nombre(), "validar", new Class<?>[]{String[].class, String[].class},
                new Object[]{columnas, valores});
        if (resultado != null) {
            throw new ErrorApi(400, resultado.toString());
        }

        // Se guardan las columnas que llegaron del formulario y las que el alumno haya cambiado.
        Map<String, String> aGuardar = new java.util.LinkedHashMap<>();
        for (int i = 0; i < columnas.length; i++) {
            String v = valores[i] == null ? "" : valores[i];
            if (recibidos.containsKey(columnas[i]) || !v.equals(antes[i])) {
                aGuardar.put(columnas[i], v);
            }
        }
        return aGuardar;
    }

    static void validarBorrado(Db.Tabla t, String id) {
        Object resultado = invocar(t.nombre(), "validarBorrado", new Class<?>[]{String.class}, new Object[]{id});
        if (resultado != null) {
            throw new ErrorApi(400, resultado.toString());
        }
    }

    private static Object invocar(String tabla, String metodo, Class<?>[] tipos, Object[] args) {
        String clase = nombreClase(tabla);
        Method m;
        try {
            m = Class.forName(clase).getMethod(metodo, tipos);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            return null; // no hay reglas para esta tabla: se acepta todo
        }
        try {
            return m.invoke(null, args);
        } catch (InvocationTargetException e) {
            Throwable causa = e.getCause();
            if (causa instanceof ErrorApi errorApi) {
                throw errorApi; // p. ej. Util.existe(...) sobre una tabla que aun no existe
            }
            System.err.println("\n*** Error dentro de " + clase + "." + metodo + " ***");
            causa.printStackTrace();
            throw new ErrorApi(500, "Error en tu codigo Java (" + clase.substring(7) + "." + metodo + "): "
                    + causa + ". Mira la consola de IntelliJ para ver la linea exacta.");
        } catch (IllegalAccessException e) {
            throw new ErrorApi(500, "El metodo " + clase + "." + metodo + " debe ser public static.");
        }
    }
}
