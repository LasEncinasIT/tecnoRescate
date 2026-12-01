package tecnorescate.framework;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Ayuda para las pruebas que necesitan MySQL (parte del esqueleto: no hace falta tocarla).
 *
 * Lee config.properties y config.local.properties, igual que la aplicación.
 * Si MySQL no está arrancado, las pruebas que lo necesitan se saltan en vez de fallar.
 */
public final class ConexionPruebas {

    private static Boolean disponible;

    private ConexionPruebas() {
    }

    /** Configura la conexión y dice si MySQL responde. */
    public static synchronized boolean disponible() {
        if (disponible == null) {
            disponible = configurar(System.getProperty("db.url"),
                    System.getProperty("db.usuario"), System.getProperty("db.password"));
        }
        return disponible;
    }

    /** Usa esta URL, usuario y contraseña; si alguno es null, los lee de config.properties. */
    public static synchronized boolean configurar(String url, String usuario, String password) {
        Properties p = new Properties();
        for (String fichero : new String[]{"config.properties", "config.local.properties"}) {
            if (Files.exists(Path.of(fichero))) {
                try (FileInputStream in = new FileInputStream(fichero)) {
                    p.load(in);
                } catch (IOException e) {
                    return false;
                }
            }
        }
        Db.url = url != null ? url : p.getProperty("db.url");
        Db.usuario = usuario != null ? usuario : p.getProperty("db.usuario");
        Db.password = password != null ? password : p.getProperty("db.password");
        if (Db.url == null) {
            disponible = false;
            return false;
        }
        try (Connection con = Db.conectar()) {
            disponible = con.isValid(2);
        } catch (SQLException e) {
            disponible = false;
        }
        return disponible;
    }

    /** Una conexión nueva con la configuración actual. */
    public static Connection conexion() throws SQLException {
        return Db.conectar();
    }
}
