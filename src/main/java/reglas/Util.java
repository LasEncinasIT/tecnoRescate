package reglas;

import tecnorescate.framework.Db;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Herramientas para escribir las reglas de negocio.
 *
 * Los metodos de la PRIMERA parte (valor, cambiar, estaVacio, esNumero, estaEnLista,
 * esDecimal y aNumero)
 * solo usan arrays, bucles y condicionales: leedlos y aseguraos de entenderlos.
 *
 * Los de la SEGUNDA parte (existe, contar, buscar) consultan la base de datos.
 * No hace falta saber como funcionan por dentro: solo como se usan.
 */
public class Util {

    // ==================================================================
    // PRIMERA PARTE: trabajo con arrays
    // ==================================================================

    /**
     * Devuelve el valor de una columna.
     * Ejemplo: Util.valor(columnas, valores, "nombre")  ->  "Ana"
     * Si la columna no existe devuelve null.
     */
    public static String valor(String[] columnas, String[] valores, String nombreColumna) {
        for (int i = 0; i < columnas.length; i++) {
            if (columnas[i].equalsIgnoreCase(nombreColumna)) {
                return valores[i];
            }
        }
        return null;
    }

    /**
     * Cambia el valor de una columna antes de guardarla en la base de datos.
     * Ejemplo: Util.cambiar(columnas, valores, "codigo_qr", qr.toUpperCase());
     */
    public static void cambiar(String[] columnas, String[] valores, String nombreColumna, String nuevoValor) {
        for (int i = 0; i < columnas.length; i++) {
            if (columnas[i].equalsIgnoreCase(nombreColumna)) {
                valores[i] = nuevoValor;
            }
        }
    }

    /** true si el texto es null, "" o solo espacios. */
    public static boolean estaVacio(String texto) {
        return texto == null || texto.trim().equals("");
    }

    /** true si todos los caracteres del texto son digitos (0-9). */
    public static boolean esNumero(String texto) {
        if (estaVacio(texto)) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * true si el texto es igual a alguno de los elementos del array.
     * Ejemplo: Util.estaEnLista(rol, new String[]{"Alumno", "Familiar"})
     */
    public static boolean estaEnLista(String texto, String[] lista) {
        for (int i = 0; i < lista.length; i++) {
            if (lista[i].equals(texto)) {
                return true;
            }
        }
        return false;
    }

    /**
     * true si el texto es un numero, con o sin decimales y con o sin signo.
     * Acepta el punto y la coma: "7", "7.5", "7,5", "-2".
     * Usadlo antes de aNumero(...) con precios y pesos.
     */
    public static boolean esDecimal(String texto) {
        if (estaVacio(texto)) {
            return false;
        }
        String t = texto.trim().replace(',', '.');
        int digitos = 0;
        int puntos = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (Character.isDigit(c)) {
                digitos++;
            } else if (c == '.') {
                puntos++;
            } else if (c == '-' && i == 0) {
                // un signo menos solo al principio
            } else {
                return false;
            }
        }
        return digitos > 0 && puntos <= 1;
    }

    /**
     * Convierte un texto en numero para poder compararlo.
     * Ejemplo: Util.aNumero("7,5") -> 7.5
     * Comprobad antes con Util.esDecimal(texto): si no es un numero, devuelve 0.
     */
    public static double aNumero(String texto) {
        if (!esDecimal(texto)) {
            return 0;
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    // ==================================================================
    // SEGUNDA PARTE: consultas a la base de datos (ya programadas)
    // ==================================================================

    /**
     * true si en la tabla hay algun registro con columna = valor.
     * Ejemplo: Util.existe("raee", "codigo_qr", "QR-EQ-001")
     */
    public static boolean existe(String tabla, String columna, String valor) {
        return contar(tabla, columna, valor) > 0;
    }

    /**
     * Cuantos registros de la tabla tienen columna = valor.
     * Ejemplo: Util.contar("equipo", "id_donante", "3")
     */
    public static int contar(String tabla, String columna, String valor) {
        return filas(tabla, columna, valor).size();
    }

    /**
     * Devuelve en un array los valores de "columnaResultado" de los registros con columnaFiltro = valorFiltro,
     * ordenados por clave primaria (el ultimo es el mas reciente si la clave es AUTO_INCREMENT).
     * Ejemplo: tareas hechas sobre un equipo:
     *   String[] tareas = Util.buscar("intervencion", "id_tarea", "codigo_qr", "QR-EQ-001");
     */
    public static String[] buscar(String tabla, String columnaResultado, String columnaFiltro, String valorFiltro) {
        List<Map<String, String>> filas = filas(tabla, columnaFiltro, valorFiltro);
        String[] resultado = new String[filas.size()];
        for (int i = 0; i < resultado.length; i++) {
            resultado[i] = filas.get(i).get(columnaResultado);
        }
        return resultado;
    }

    private static List<Map<String, String>> filas(String tabla, String columna, String valor) {
        Map<String, String> filtro = new HashMap<>();
        filtro.put(columna, valor);
        return Db.listar(Db.describir(tabla), filtro);
    }
}
