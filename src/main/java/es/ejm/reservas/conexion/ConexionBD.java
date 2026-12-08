package es.ejm.reservas.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String FICHERO_PROPIEDADES = "db.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        cargarConfiguracion();
    }

    private ConexionBD() {
    }

    private static void cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream is = ConexionBD.class.getClassLoader().getResourceAsStream(FICHERO_PROPIEDADES)) {
            if (is == null) {
                throw new RuntimeException("No se encontró el fichero '" + FICHERO_PROPIEDADES + "' en src/main/resources.");
            }
            props.load(is);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Error al leer la configuración de base de datos: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}