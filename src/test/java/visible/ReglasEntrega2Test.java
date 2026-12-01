package visible;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import reglas.ReglasComponente;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static visible.Diccionario.fila;

/**
 * Pruebas visibles de las reglas de componente (Entrega 2; no necesitan MySQL).
 * Las de raee y articulo están en ReglasConMySQLTest, porque consultan otras tablas.
 * Ejecutad solo las de la Entrega 2 con:  mvn test -Dgroups=entrega2
 */
@Tag("entrega2")
class ReglasEntrega2Test {

    @Test
    @DisplayName("componente: uno donado directamente se guarda")
    void componenteDonado() {
        String[][] r = fila("componente", "codigo_qr", "QR-CMP-001", "descripcion", "RAM 8 GB DDR4",
                "id_donante", "1", "estado", "Disponible");
        assertNull(ReglasComponente.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("componente: uno sacado de un despiece se guarda")
    void componenteDespiece() {
        String[][] r = fila("componente", "codigo_qr", "QR-CMP-002", "descripcion", "Disco SSD 256 GB",
                "codigo_qr_origen", "QR-EQ-001", "estado", "Disponible");
        assertNull(ReglasComponente.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("componente: un QR con formato incorrecto no se guarda")
    void componenteQrIncorrecto() {
        String[][] r = fila("componente", "codigo_qr", "QR-EQ-001", "descripcion", "RAM",
                "id_donante", "1", "estado", "Disponible");
        assertNotNull(ReglasComponente.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("componente: con donante y con equipo de origen a la vez no se guarda")
    void componenteDobleOrigen() {
        String[][] r = fila("componente", "codigo_qr", "QR-CMP-003", "descripcion", "Fuente",
                "id_donante", "1", "codigo_qr_origen", "QR-EQ-001", "estado", "Disponible");
        assertNotNull(ReglasComponente.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("componente: el destino no puede ser el mismo equipo que el origen")
    void componenteDestinoIgualOrigen() {
        String[][] r = fila("componente", "codigo_qr", "QR-CMP-004", "descripcion", "Disco",
                "codigo_qr_origen", "QR-EQ-001", "codigo_qr_destino", "QR-EQ-001", "estado", "Usado");
        assertNotNull(ReglasComponente.validar(r[0], r[1]));
    }
}
