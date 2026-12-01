package reglas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReglasDonanteTest {

    private static final String[] COLUMNAS = {"id_donante", "nombre", "apellidos", "correo", "rol", "curso"};

    @Test
    void alumnoValidoNormalizaCorreo() {
        String[] valores = {"", "Ana", "Gomez", "  ANA@Centro.ES ", "Alumno", "1º DAM"};

        assertNull(ReglasDonante.validar(COLUMNAS, valores));
        assertEquals("ana@centro.es", valores[3]);
        assertEquals("1º DAM", valores[5]);
    }

    @Test
    void alumnoSinCursoFalla() {
        String[] valores = {"", "Ana", "Gomez", "ana@centro.es", "Alumno", ""};

        assertNotNull(ReglasDonante.validar(COLUMNAS, valores));
    }

    @Test
    void profesorLimpiaCurso() {
        String[] valores = {"", "Luis", "Perez", "luis@centro.es", "Profesor", "1º DAM"};

        assertNull(ReglasDonante.validar(COLUMNAS, valores));
        assertEquals("", valores[5]);
    }

    @Test
    void correoInvalidoFalla() {
        assertNotNull(ReglasDonante.validar(COLUMNAS, new String[]{"", "Ana", "Gomez", "sin-arroba", "Profesor", ""}));
        assertNotNull(ReglasDonante.validar(COLUMNAS, new String[]{"", "Ana", "Gomez", "@centro.es", "Profesor", ""}));
        assertNotNull(ReglasDonante.validar(COLUMNAS, new String[]{"", "Ana", "Gomez", "a@b@c.es", "Profesor", ""}));
    }

    @Test
    void nombreVacioFalla() {
        String[] valores = {"", "   ", "Gomez", "ana@centro.es", "Profesor", ""};

        assertNotNull(ReglasDonante.validar(COLUMNAS, valores));
    }
}
