package visible;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import reglas.ReglasAlumno;
import reglas.ReglasEquipo;
import reglas.ReglasGrupoFp;
import reglas.ReglasTarea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static visible.Diccionario.fila;
import static visible.Diccionario.valor;

/**
 * Pruebas visibles de las reglas de la Entrega 1 (no necesitan MySQL).
 * Ejecutad solo estas con:  mvn test -Dgroups=entrega1
 * La corrección usa estas y otras parecidas.
 */
@Tag("entrega1")
class ReglasEntrega1Test {

    // ------------------------------------------------------------ equipo

    @Test
    @DisplayName("equipo: un equipo correcto se guarda y el QR pasa a mayúsculas")
    void equipoCorrecto() {
        String[][] r = fila("equipo", "codigo_qr", "qr-eq-001", "tipo", "Torre",
                "marca", "Dell", "modelo", "OptiPlex 7010", "id_donante", "1");
        assertNull(ReglasEquipo.validar(r[0], r[1]), "Un equipo correcto debe guardarse (validar devuelve null)");
        assertEquals("QR-EQ-001", valor(r, "codigo_qr"), "El QR debe guardarse en mayúsculas");
    }

    @Test
    @DisplayName("equipo: un QR con formato incorrecto no se guarda")
    void equipoQrIncorrecto() {
        String[][] r = fila("equipo", "codigo_qr", "QR-EQ-01", "tipo", "Torre",
                "marca", "Dell", "modelo", "OptiPlex", "id_donante", "1");
        assertNotNull(ReglasEquipo.validar(r[0], r[1]), "QR-EQ-01 solo tiene dos dígitos");
    }

    @Test
    @DisplayName("equipo: un tipo que no está en la lista no se guarda")
    void equipoTipoIncorrecto() {
        String[][] r = fila("equipo", "codigo_qr", "QR-EQ-002", "tipo", "Tablet",
                "marca", "Lenovo", "modelo", "Tab", "id_donante", "1");
        assertNotNull(ReglasEquipo.validar(r[0], r[1]), "Tablet no es un tipo válido");
    }

    @Test
    @DisplayName("equipo: sin marca solo se admite el tipo Otros")
    void equipoMarcaObligatoria() {
        String[][] torre = fila("equipo", "codigo_qr", "QR-EQ-003", "tipo", "Torre", "modelo", "X", "id_donante", "1");
        assertNotNull(ReglasEquipo.validar(torre[0], torre[1]), "Una Torre sin marca no debe guardarse");

        String[][] otros = fila("equipo", "codigo_qr", "QR-EQ-004", "tipo", "Otros", "id_donante", "1");
        assertNull(ReglasEquipo.validar(otros[0], otros[1]), "Un equipo de tipo Otros puede ir sin marca ni modelo");
    }

    // ------------------------------------------------------------ grupo_fp

    @Test
    @DisplayName("grupo_fp: un grupo correcto se guarda en mayúsculas")
    void grupoCorrecto() {
        String[][] r = fila("grupo_fp", "id_grupo", "dam1", "nombre", "1º DAM", "nivel", "CFGS");
        assertNull(ReglasGrupoFp.validar(r[0], r[1]));
        assertEquals("DAM1", valor(r, "id_grupo"));
    }

    @Test
    @DisplayName("grupo_fp: un nivel que no es FPB, CFGM ni CFGS no se guarda")
    void grupoNivelIncorrecto() {
        String[][] r = fila("grupo_fp", "id_grupo", "SMR1", "nombre", "1º SMR", "nivel", "GM");
        assertNotNull(ReglasGrupoFp.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("grupo_fp: un código que no termina en número no se guarda")
    void grupoSinNumero() {
        String[][] r = fila("grupo_fp", "id_grupo", "DAM", "nombre", "DAM", "nivel", "CFGS");
        assertNotNull(ReglasGrupoFp.validar(r[0], r[1]));
    }

    // ------------------------------------------------------------ alumno

    @Test
    @DisplayName("alumno: un alumno correcto se guarda")
    void alumnoCorrecto() {
        String[][] r = fila("alumno", "expediente", "20261234", "nombre", "Ana", "apellidos", "Pérez", "id_grupo", "DAM1");
        assertNull(ReglasAlumno.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("alumno: sin apellidos no se guarda")
    void alumnoSinApellidos() {
        String[][] r = fila("alumno", "expediente", "20261234", "nombre", "Ana", "id_grupo", "DAM1");
        assertNotNull(ReglasAlumno.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("alumno: un expediente con letras no se guarda")
    void alumnoExpedienteConLetras() {
        String[][] r = fila("alumno", "expediente", "12A45", "nombre", "Ana", "apellidos", "Pérez", "id_grupo", "DAM1");
        assertNotNull(ReglasAlumno.validar(r[0], r[1]));
    }

    // ------------------------------------------------------------ tarea

    @Test
    @DisplayName("tarea: una tarea correcta se guarda")
    void tareaCorrecta() {
        String[][] r = fila("tarea", "id_tarea", "T01", "nombre", "Triaje", "id_tarea_siguiente", "T02");
        assertNull(ReglasTarea.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("tarea: un código que no es T y dos dígitos no se guarda")
    void tareaCodigoIncorrecto() {
        String[][] r = fila("tarea", "id_tarea", "T1", "nombre", "Limpieza");
        assertNotNull(ReglasTarea.validar(r[0], r[1]));
    }

    @Test
    @DisplayName("tarea: una tarea no puede ser su propia tarea siguiente")
    void tareaSiguienteEsElla() {
        String[][] r = fila("tarea", "id_tarea", "T03", "nombre", "Formateo", "id_tarea_siguiente", "T03");
        assertNotNull(ReglasTarea.validar(r[0], r[1]));
    }
}
