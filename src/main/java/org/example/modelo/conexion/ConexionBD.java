package org.example.modelo.conexion;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final ConexionBD INSTANCIA = new ConexionBD();

    private Connection conexion;

    private ConexionBD() {
    }

    public static ConexionBD getInstance() {
        return INSTANCIA;
    }

    public static Connection getConnection() throws SQLException {
        return INSTANCIA.abrirConexion();
    }

    private synchronized Connection abrirConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            Properties propiedades = cargarPropiedades();
            String url = propiedadObligatoria(propiedades, "db.url");
            String usuario = propiedadObligatoria(propiedades, "db.user");
            if (!propiedades.containsKey("db.password")) {
                throw new SQLException("Falta la propiedad obligatoria 'db.password' en database.properties.");
            }
            String clave = propiedades.getProperty("db.password");
            conexion = DriverManager.getConnection(url, usuario, clave);
        }
        return conexion;
    }

    public static void close() throws SQLException {
        INSTANCIA.cerrarConexion();
    }

    private synchronized void cerrarConexion() throws SQLException {
        if (conexion != null) {
            try {
                conexion.close();
            } finally {
                conexion = null;
            }
        }
    }

    private Properties cargarPropiedades() throws SQLException {
        String ruta = System.getProperty("gestorpesca.config", "database.properties");
        Path archivo = Path.of(ruta);
        Properties propiedades = new Properties();
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        } catch (IOException ex) {
            throw new SQLException("No se pudo leer " + archivo.toAbsolutePath()
                    + ". Crea el archivo a partir de database.properties.example.", ex);
        }
        return propiedades;
    }

    private String propiedadObligatoria(Properties propiedades, String nombre) throws SQLException {
        String valor = propiedades.getProperty(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            throw new SQLException("Falta la propiedad obligatoria '" + nombre + "' en database.properties.");
        }
        return valor.trim();
    }
}