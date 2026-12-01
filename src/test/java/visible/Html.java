package visible;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lector sencillo de las páginas HTML para las pruebas (parte del esqueleto: no hace falta tocarla).
 * Ignora los comentarios <!-- ... -->, así que los ejemplos comentados no cuentan.
 */
final class Html {

    static final Path CARPETA = Path.of("src/main/resources/public");

    private static final Pattern COMENTARIO = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern ETIQUETA = Pattern.compile("<([a-zA-Z][a-zA-Z0-9]*)\\b([^>]*)>");
    private static final Pattern ATRIBUTO = Pattern.compile("([a-zA-Z_:][-a-zA-Z0-9_:.]*)\\s*=\\s*(\"([^\"]*)\"|'([^']*)')");
    private static final Pattern FORM = Pattern.compile("<form\\b([^>]*)>(.*?)</form>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    /** Una etiqueta con su nombre y sus atributos. */
    record Etiqueta(String nombre, Map<String, String> atributos) {
        String attr(String n) {
            return atributos.get(n);
        }
    }

    private Html() {
    }

    static boolean existe(String pagina) {
        return Files.isRegularFile(CARPETA.resolve(pagina));
    }

    static String leer(String pagina) {
        try {
            return COMENTARIO.matcher(Files.readString(CARPETA.resolve(pagina), StandardCharsets.UTF_8)).replaceAll("");
        } catch (IOException e) {
            return "";
        }
    }

    static List<Etiqueta> etiquetas(String html) {
        List<Etiqueta> lista = new ArrayList<>();
        Matcher m = ETIQUETA.matcher(html);
        while (m.find()) {
            lista.add(new Etiqueta(m.group(1).toLowerCase(), atributos(m.group(2))));
        }
        return lista;
    }

    static Map<String, String> atributos(String texto) {
        Map<String, String> mapa = new LinkedHashMap<>();
        Matcher a = ATRIBUTO.matcher(texto);
        while (a.find()) {
            mapa.put(a.group(1).toLowerCase(), a.group(3) != null ? a.group(3) : a.group(4));
        }
        return mapa;
    }

    /** Las etiquetas de dentro del primer <form data-tabla="tabla">, o null si no hay. */
    static List<Etiqueta> formulario(String html, String tabla) {
        Matcher m = FORM.matcher(html);
        while (m.find()) {
            if (tabla.equals(atributos(m.group(1)).get("data-tabla"))) {
                return etiquetas(m.group(2));
            }
        }
        return null;
    }

    /** Los name de los campos (input, select, textarea) de una lista de etiquetas. */
    static List<String> campos(List<Etiqueta> etiquetas) {
        List<String> nombres = new ArrayList<>();
        for (Etiqueta e : etiquetas) {
            if ((e.nombre().equals("input") || e.nombre().equals("select") || e.nombre().equals("textarea"))
                    && e.attr("name") != null) {
                nombres.add(e.attr("name"));
            }
        }
        return nombres;
    }

    /** Las etiquetas con ese nombre y ese valor de atributo. */
    static List<Etiqueta> buscar(String html, String etiqueta, String atributo, String valor) {
        List<Etiqueta> lista = new ArrayList<>();
        for (Etiqueta e : etiquetas(html)) {
            if (e.nombre().equals(etiqueta) && valor.equals(e.attr(atributo))) {
                lista.add(e);
            }
        }
        return lista;
    }

    /** Los href de todos los enlaces <a>. */
    static List<String> enlaces(String html) {
        List<String> lista = new ArrayList<>();
        for (Etiqueta e : etiquetas(html)) {
            if (e.nombre().equals("a") && e.attr("href") != null) {
                lista.add(e.attr("href"));
            }
        }
        return lista;
    }
}
