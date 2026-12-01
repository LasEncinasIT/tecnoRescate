package reglas;

/**
 * Reglas de negocio de la tabla "intervencion".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar (regla 2 del enunciado):
 *  1. Debe indicarse el QR de un equipo o de un componente: al menos uno (pueden ir los dos).
 *  2. Las observaciones son obligatorias si la tarea es "Triaje".
 *     Ojo: en la intervencion solo llega el codigo de la tarea (por ejemplo "T01"),
 *     no su nombre. Buscad el nombre en la tabla tarea:
 *       String[] nombres = Util.buscar("tarea", "nombre", "id_tarea", idTarea);
 *     Si nombres.length > 0, nombres[0] es el nombre de esa tarea.
 *  3. Si hay QR de equipo y ese equipo ya esta en RAEE, no se guarda (devolved un mensaje de error):
 *     no se puede seguir trabajando en el.
 *     Pista: Util.existe("raee", "codigo_qr", qr)
 *     Necesita que exista la tabla raee (se crea el miercoles). Antes, el programa
 *     dira "No existe la tabla 'raee'" al guardar una intervencion.
 */
public class ReglasIntervencion {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
