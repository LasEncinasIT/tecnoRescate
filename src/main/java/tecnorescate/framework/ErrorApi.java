package tecnorescate.framework;

/**
 * Error que se devuelve al navegador con un codigo HTTP y un mensaje legible.
 * (Parte del esqueleto: el alumnado no necesita modificar este fichero.)
 */
public class ErrorApi extends RuntimeException {
    private final int estado;

    public ErrorApi(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public int getEstado() {
        return estado;
    }
}
