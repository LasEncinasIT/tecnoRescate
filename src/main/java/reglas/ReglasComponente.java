package reglas;

/**
 * Reglas de negocio de la tabla "componente".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar:
 *  1. El codigo QR tiene el formato QR-CMP-000 (tres digitos).
 *  2. Regla 3 del enunciado: el componente viene de UNA donacion directa (id_donante)
 *     o de UN despiece (codigo_qr_origen). Exactamente uno de los dos.
 *  3. Si tiene codigo_qr_destino (ya se ha montado en otro equipo), no puede quedar
 *     "Disponible": o devolveis un error, o cambiais el estado a "Usado".
 *  4. El destino no puede ser el mismo equipo que el origen.
 */
public class ReglasComponente {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
