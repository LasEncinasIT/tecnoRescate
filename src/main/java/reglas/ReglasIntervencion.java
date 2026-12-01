package reglas;

/**
 * Reglas de negocio de la tabla "intervencion".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar:
 *  1. Debe indicarse el QR de un equipo o de un componente (al menos uno).
 *  2. Las observaciones son obligatorias si la tarea es "Triaje".
 *  3. (Avanzada) Avisar si el equipo ya esta en RAEE: no se puede seguir trabajando en el.
 *     Pista: Util.existe("raee", "codigo_qr", qr)
 */
public class ReglasIntervencion {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
