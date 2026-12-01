package reglas;

/**
 * Reglas de negocio de la tabla "equipo".
 * Fijaos en ReglasDonante.java, que esta resuelto, como ejemplo.
 *
 * Reglas que hay que programar:
 *  1. El codigo QR tiene el formato QR-EQ-000 (tres digitos). Guardadlo siempre en mayusculas.
 *  2. El tipo debe ser: Torre, Portátil, Monitor, Teclado/Ratón, Componente u Otros.
 *  3. Marca y modelo son obligatorios salvo para el tipo "Otros".
 */
public class ReglasEquipo {

    public static String validar(String[] columnas, String[] valores) {
        // TODO: programar las reglas de arriba
        return null;
    }
}
