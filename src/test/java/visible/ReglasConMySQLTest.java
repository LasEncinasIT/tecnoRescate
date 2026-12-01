package visible;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import reglas.ReglasArticulo;
import reglas.ReglasIntervencion;
import reglas.ReglasRaee;
import tecnorescate.framework.ConexionPruebas;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static visible.Diccionario.fila;
import static visible.Diccionario.valor;

/**
 * Pruebas visibles de las reglas que consultan otras tablas con Util.existe o Util.buscar.
 * Necesitan MySQL arrancado y vuestras tablas creadas; si MySQL no responde, se saltan.
 * No escriben nada en vuestra base de datos.
 */
class ReglasConMySQLTest {

    @BeforeAll
    static void conectar() {
        assumeTrue(ConexionPruebas.disponible(), "MySQL no responde: arrancadlo para ejecutar estas pruebas");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("intervencion: sin QR de equipo ni de componente no se guarda")
    void intervencionSinQr() {
        String[][] r = fila("intervencion", "id_tarea", "T02", "id_alumno", "1", "observaciones", "Limpieza interior");
        assertNotNull(ReglasIntervencion.validar(r[0], r[1]));
    }

    @Test
    @Tag("entrega2")
    @DisplayName("raee: un peso de 0 kg no se guarda")
    void raeePesoCero() {
        String[][] r = fila("raee", "codigo_qr", "QR-EQ-999", "peso_kg", "0", "fecha_salida", "2026-12-10");
        assertNotNull(ReglasRaee.validar(r[0], r[1]));
    }

    @Test
    @Tag("entrega2")
    @DisplayName("articulo: un precio de más de 50 euros no se guarda")
    void articuloPrecioAlto() {
        String[][] r = fila("articulo", "codigo_qr", "QR-EQ-999", "precio", "51", "estado", "Disponible");
        assertNotNull(ReglasArticulo.validar(r[0], r[1]));
    }

    @Test
    @Tag("entrega2")
    @DisplayName("articulo: vendido sin fecha de venta no se guarda")
    void articuloVendidoSinFecha() {
        String[][] r = fila("articulo", "codigo_qr", "QR-EQ-999", "precio", "10", "estado", "Vendido");
        assertNotNull(ReglasArticulo.validar(r[0], r[1]));
    }

    @Test
    @Tag("entrega2")
    @DisplayName("articulo: disponible borra la fecha de venta")
    void articuloDisponibleBorraFecha() {
        String[][] r = fila("articulo", "codigo_qr", "QR-EQ-999", "precio", "10", "estado", "Disponible",
                "fecha_venta", "2026-12-01");
        assertNull(ReglasArticulo.validar(r[0], r[1]));
        String fecha = valor(r, "fecha_venta");
        assertTrue(fecha == null || fecha.isBlank(), "Con estado Disponible, la fecha de venta debe quedar vacía");
    }
}
