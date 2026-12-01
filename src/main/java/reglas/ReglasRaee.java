package reglas;

/**
 * Reglas de negocio de la tabla "raee".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar:
 *  1. El peso debe ser un numero mayor que 0 (puede llevar decimales: "7.5").
 *     Pista: Util.esDecimal(peso) y Util.aNumero(peso)
 *  2. Regla 4 del enunciado: un equipo que esta en el mercadillo no puede ir a RAEE.
 *     Pista: Util.existe("articulo", "codigo_qr", qr)
 *
 * El peso tambien lo comprueba el CHECK de MySQL: esta regla va en los dos sitios.
 */
public class ReglasRaee {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
