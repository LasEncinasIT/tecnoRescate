package visible;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tecnorescate.framework.ConexionPruebas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Pruebas visibles del DDL: miran las tablas que tenéis creadas AHORA en MySQL
 * (no leen el fichero). Antes de pasarlas, ejecutad sql/01_esquema.sql entero en Workbench.
 * Comprueban los nombres de columna, la PRIMARY KEY y las FOREIGN KEY.
 * No escriben nada en vuestra base de datos. Si MySQL no responde, se saltan.
 * La corrección comprueba además los ENUM, UNIQUE, NOT NULL, DEFAULT y CHECK.
 */
class DdlTest {

    @BeforeAll
    static void conectar() {
        assumeTrue(ConexionPruebas.disponible(), "MySQL no responde: arrancadlo para ejecutar estas pruebas");
    }

    private static List<String> lista(String sql, String... parametros) throws SQLException {
        List<String> resultado = new ArrayList<>();
        try (Connection con = ConexionPruebas.conexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(rs.getString(1));
                }
            }
        }
        return resultado;
    }

    /** Columnas, PRIMARY KEY y FOREIGN KEY de una tabla. fks: columna, tabla, columna, ... */
    static void tabla(String tabla, String pk, String... fks) throws SQLException {
        List<String> hay = lista("SELECT COLUMN_NAME FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?", tabla);
        assertFalse(hay.isEmpty(), "No existe la tabla " + tabla
                + ". ¿Habéis ejecutado sql/01_esquema.sql entero en Workbench?");

        List<String> faltan = new ArrayList<>();
        for (String c : Diccionario.COLUMNAS.get(tabla)) {
            if (!hay.contains(c)) {
                faltan.add(c);
            }
        }
        assertTrue(faltan.isEmpty(), "A " + tabla + " le faltan columnas: " + faltan);

        List<String> clave = lista("SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND CONSTRAINT_NAME = 'PRIMARY'", tabla);
        assertEquals(List.of(pk), clave, "La PRIMARY KEY de " + tabla + " debe ser solo " + pk);

        for (int i = 0; i < fks.length; i += 3) {
            List<String> n = lista("SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ? "
                            + "AND REFERENCED_TABLE_NAME = ? AND REFERENCED_COLUMN_NAME = ?",
                    tabla, fks[i], fks[i + 1], fks[i + 2]);
            assertFalse(n.isEmpty(), "Falta la FOREIGN KEY " + tabla + "." + fks[i]
                    + " -> " + fks[i + 1] + "." + fks[i + 2]);
        }
    }

    // ------------------------------------------------------------ Entrega 1

    @Test
    @Tag("entrega1")
    @DisplayName("equipo: columnas, PRIMARY KEY y FOREIGN KEY")
    void equipo() throws SQLException {
        tabla("equipo", "codigo_qr", "id_donante", "donante", "id_donante");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("grupo_fp: columnas y PRIMARY KEY")
    void grupoFp() throws SQLException {
        tabla("grupo_fp", "id_grupo");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("alumno: columnas, PRIMARY KEY y FOREIGN KEY")
    void alumno() throws SQLException {
        tabla("alumno", "id_alumno", "id_grupo", "grupo_fp", "id_grupo");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("tarea: columnas, PRIMARY KEY y FOREIGN KEY a sí misma")
    void tarea() throws SQLException {
        tabla("tarea", "id_tarea", "id_tarea_siguiente", "tarea", "id_tarea");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("intervencion: columnas, PRIMARY KEY y FOREIGN KEY a equipo, tarea y alumno")
    void intervencion() throws SQLException {
        tabla("intervencion", "id_intervencion",
                "codigo_qr", "equipo", "codigo_qr",
                "id_tarea", "tarea", "id_tarea",
                "id_alumno", "alumno", "id_alumno");
    }

    // ------------------------------------------------------------ Entrega 2

    @Test
    @Tag("entrega2")
    @DisplayName("componente: columnas, PRIMARY KEY y FOREIGN KEY")
    void componente() throws SQLException {
        tabla("componente", "codigo_qr",
                "id_donante", "donante", "id_donante",
                "codigo_qr_origen", "equipo", "codigo_qr",
                "codigo_qr_destino", "equipo", "codigo_qr");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("intervencion: FOREIGN KEY a componente")
    void intervencionComponente() throws SQLException {
        tabla("intervencion", "id_intervencion", "codigo_qr_componente", "componente", "codigo_qr");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("raee: columnas, PRIMARY KEY y FOREIGN KEY")
    void raee() throws SQLException {
        tabla("raee", "id_raee", "codigo_qr", "equipo", "codigo_qr");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("articulo: columnas, PRIMARY KEY y FOREIGN KEY")
    void articulo() throws SQLException {
        tabla("articulo", "id_articulo", "codigo_qr", "equipo", "codigo_qr");
    }
}
