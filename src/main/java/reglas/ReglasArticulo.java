package reglas;

/**
 * Reglas de negocio de la tabla "articulo".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar:
 *  1. El precio simbolico es un numero entre 0 y 50 euros, ambos incluidos
 *     (puede llevar decimales). Pista: Util.esDecimal(precio) y Util.aNumero(precio)
 *  2. Si el estado es "Vendido", la fecha de venta es obligatoria.
 *     Si el estado es "Disponible", la fecha de venta se borra (Util.cambiar con "").
 *     Si es "Reservado", la fecha se deja como venga.
 *  3. Regla 4 del enunciado: un equipo derivado a RAEE no puede venderse en el mercadillo.
 *     Pista: Util.existe("raee", "codigo_qr", qr)
 *
 * El precio tambien lo comprueba el CHECK de MySQL: esta regla va en los dos sitios.
 */
public class ReglasArticulo {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
