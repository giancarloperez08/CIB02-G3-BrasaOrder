package com.brasaorder.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestor de conexión JDBC hacia Microsoft SQL Server (patrón Singleton).
 * Lee la configuración desde /db.properties y permite sobrescribirla
 * con las variables de entorno BRASAORDER_DB_URL, BRASAORDER_DB_USER y BRASAORDER_DB_PASSWORD.
 */
public final class ConexionBD {

    private static ConexionBD instancia;

    private final String url;
    private final String usuario;
    private final String password;
    private Connection conexion;

    private ConexionBD() {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el archivo db.properties en el classpath.");
            }
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties: " + e.getMessage(), e);
        }
        this.url = valor("BRASAORDER_DB_URL", props.getProperty("db.url"));
        this.usuario = valor("BRASAORDER_DB_USER", props.getProperty("db.user"));
        this.password = valor("BRASAORDER_DB_PASSWORD", props.getProperty("db.password"));
        if (this.url == null || this.url.isBlank()) {
            throw new IllegalStateException("La propiedad db.url no está definida.");
        }
    }

    private static String valor(String variableEntorno, String porDefecto) {
        String env = System.getenv(variableEntorno);
        return (env != null && !env.isBlank()) ? env : porDefecto;
    }

    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Devuelve la conexión compartida; la reabre si está cerrada o inválida.
     * Los llamadores NO deben cerrar esta conexión (solo sus Statement/ResultSet).
     */
    public synchronized Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed() || !conexion.isValid(3)) {
            conexion = DriverManager.getConnection(url, usuario, password);
        }
        return conexion;
    }

    /** Cierra la conexión compartida al terminar la aplicación. */
    public synchronized void cerrar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            } finally {
                conexion = null;
            }
        }
    }
}
