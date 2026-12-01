package visible;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas visibles de las páginas HTML (no necesitan MySQL ni arrancar la aplicación).
 * Comprueban que cada página existe, que su formulario guarda en la tabla correcta con los
 * nombres de columna correctos y que tiene su listado.
 */
class PaginasTest {

    /** Comprobación común: página, formulario con los campos obligatorios y listado. */
    static void paginaDeTabla(String tabla) {
        String pagina = Diccionario.PAGINAS.get(tabla);
        assertTrue(Html.existe(pagina), "Falta la página " + pagina);
        String html = Html.leer(pagina);

        List<Html.Etiqueta> form = Html.formulario(html, tabla);
        assertNotNull(form, pagina + " necesita un <form data-tabla=\"" + tabla + "\">");
        List<String> campos = Html.campos(form);
        for (String campo : campos) {
            assertTrue(Diccionario.COLUMNAS.get(tabla).contains(campo),
                    pagina + ": el campo name=\"" + campo + "\" no es una columna de " + tabla);
        }
        for (String requerida : Diccionario.REQUERIDAS.get(tabla)) {
            assertTrue(campos.contains(requerida), pagina + ": falta el campo obligatorio name=\"" + requerida + "\"");
        }
        assertFalse(Html.buscar(html, "table", "data-listado", tabla).isEmpty(),
                pagina + " necesita una <table data-listado=\"" + tabla + "\">");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("equipos.html: formulario y listado de equipo")
    void equipos() {
        paginaDeTabla("equipo");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("grupos.html: formulario y listado de grupo_fp")
    void grupos() {
        paginaDeTabla("grupo_fp");
    }

    @Test
    @Tag("entrega1")
    @DisplayName("alumnos.html: formulario y listado de alumno")
    void alumnos() {
        paginaDeTabla("alumno");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("tareas.html: formulario y listado de tarea")
    void tareas() {
        paginaDeTabla("tarea");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("intervenciones.html: formulario y listado de intervencion")
    void intervenciones() {
        paginaDeTabla("intervencion");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("historial.html: muestra las intervenciones de un equipo")
    void historial() {
        assertTrue(Html.existe("historial.html"), "Falta la página historial.html");
        boolean filtra = Html.buscar(Html.leer("historial.html"), "table", "data-listado", "intervencion").stream()
                .anyMatch(t -> "codigo_qr".equals(t.attr("data-donde")));
        assertTrue(filtra, "historial.html necesita <table data-listado=\"intervencion\" data-donde=\"codigo_qr\">");
    }

    @Test
    @Tag("entrega2")
    @DisplayName("componentes.html, raee.html y articulos.html: formulario y listado")
    void salida() {
        paginaDeTabla("componente");
        paginaDeTabla("raee");
        paginaDeTabla("articulo");
    }
}
