package reglas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {

    @Test
    void valorYCambiarIgnoranMayusculas() {
        String[] columnas = {"Nombre", "Codigo_QR"};
        String[] valores = {"Ana", "qr-eq-001"};

        assertEquals("Ana", Util.valor(columnas, valores, "nombre"));
        assertEquals("qr-eq-001", Util.valor(columnas, valores, "codigo_qr"));
        assertNull(Util.valor(columnas, valores, "inexistente"));

        Util.cambiar(columnas, valores, "codigo_qr", "QR-EQ-001");
        assertEquals("QR-EQ-001", valores[1]);
    }

    @Test
    void estaVacio() {
        assertTrue(Util.estaVacio(null));
        assertTrue(Util.estaVacio(""));
        assertTrue(Util.estaVacio("   \t  "));
        assertFalse(Util.estaVacio("hola"));
    }

    @Test
    void esDecimalYANumero() {
        assertTrue(Util.esDecimal("7"));
        assertTrue(Util.esDecimal("7.5"));
        assertTrue(Util.esDecimal("7,5"));
        assertTrue(Util.esDecimal("-2"));
        assertFalse(Util.esDecimal(""));
        assertFalse(Util.esDecimal(null));
        assertFalse(Util.esDecimal("1.2.3"));
        assertFalse(Util.esDecimal("12a"));
        assertFalse(Util.esDecimal("-"));
        assertFalse(Util.esDecimal("5-"));
        assertEquals(7.5, Util.aNumero("7,5"), 0.0001);
        assertEquals(-2, Util.aNumero("-2"), 0.0001);
        assertEquals(0, Util.aNumero("abc"), 0.0001);
    }

    @Test
    void esNumero() {
        assertTrue(Util.esNumero("0"));
        assertTrue(Util.esNumero("12345"));
        assertFalse(Util.esNumero(""));
        assertFalse(Util.esNumero(null));
        assertFalse(Util.esNumero("12a3"));
        assertFalse(Util.esNumero("-5"));
        assertFalse(Util.esNumero("3.14"));
    }

    @Test
    void estaEnLista() {
        String[] roles = {"Alumno", "Profesor", "Familiar", "Otros"};
        assertTrue(Util.estaEnLista("Alumno", roles));
        assertTrue(Util.estaEnLista("Otros", roles));
        assertFalse(Util.estaEnLista("Invitado", roles));
        assertFalse(Util.estaEnLista(null, roles));
    }
}
