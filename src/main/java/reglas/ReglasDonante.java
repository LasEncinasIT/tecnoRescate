package reglas;

/**
 * EJEMPLO RESUELTO: reglas de negocio de la tabla "donante".
 *
 * El esqueleto llama a validar(...) ANTES de cada alta o modificacion.
 *   - columnas: nombres de las columnas de la tabla, en el orden del CREATE TABLE.
 *   - valores:  el valor de cada columna (siempre texto; "" si esta vacio).
 *               columnas[i] y valores[i] van juntos.
 *
 * Devolver null            -> todo correcto, se guarda.
 * Devolver un texto        -> no se guarda y el texto aparece en la pagina.
 * Cambiar valores[i]       -> se guarda el valor cambiado.
 */
public class ReglasDonante {

    static final String[] ROLES = {"Alumno", "Profesor", "Familiar", "Otros"};
    static final String[] ROLES_CON_CURSO = {"Alumno", "Familiar"};

    public static String validar(String[] columnas, String[] valores) {
        String nombre = Util.valor(columnas, valores, "nombre");
        String correo = Util.valor(columnas, valores, "correo");
        String rol = Util.valor(columnas, valores, "rol");
        String curso = Util.valor(columnas, valores, "curso");

        if (Util.estaVacio(nombre)) {
            return "El nombre es obligatorio";
        }

        // El correo debe tener exactamente una @ y no estar ni al principio ni al final
        int arrobas = 0;
        for (int i = 0; i < correo.length(); i++) {
            if (correo.charAt(i) == '@') {
                arrobas++;
            }
        }
        if (arrobas != 1 || correo.startsWith("@") || correo.endsWith("@")) {
            return "El correo electronico no es valido";
        }

        if (!Util.estaEnLista(rol, ROLES)) {
            return "El rol debe ser Alumno, Profesor, Familiar u Otros";
        }

        // Regla del enunciado: alumnos y familiares deben indicar el curso
        if (Util.estaEnLista(rol, ROLES_CON_CURSO) && Util.estaVacio(curso)) {
            return "Para alumnos y familiares hay que indicar el curso";
        }
        // ...y el resto no lo necesita: lo borramos para no guardar datos incoherentes
        if (!Util.estaEnLista(rol, ROLES_CON_CURSO)) {
            Util.cambiar(columnas, valores, "curso", "");
        }

        // Guardamos el correo siempre en minusculas
        Util.cambiar(columnas, valores, "correo", correo.trim().toLowerCase());

        return null;
    }

    /*
     * validarBorrado(...) es opcional: se llama antes de borrar un registro
     * y, si devuelve un texto, el borrado se cancela.
     *
     * Descomentadlo cuando exista la tabla "equipo" (si no, dara error).
     * Nota: si equipo.id_donante es una FOREIGN KEY, MySQL ya impide este borrado;
     * con esta regla el mensaje es mas claro.
     *
    public static String validarBorrado(String id) {
        if (Util.existe("equipo", "id_donante", id)) {
            return "No se puede borrar un donante que ya ha entregado equipos";
        }
        return null;
    }
     */
}
