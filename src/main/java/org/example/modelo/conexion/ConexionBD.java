package org.example.modelo.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/gestor_pesca";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection conn;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        // Los DAO comparten la conexión. La abrimos al primer uso o si la anterior ya se cerró.
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return conn;
    }

    public static void close() throws SQLException {
        if (conn != null) {
            conn.close();
            conn = null;
        }
    }
}