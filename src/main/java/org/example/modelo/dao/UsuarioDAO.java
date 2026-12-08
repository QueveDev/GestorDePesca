package org.example.modelo.dao;

import org.example.modelo.Usuario;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;

public class UsuarioDAO {
    private static final int ITERACIONES = 600000;
    private static final SecureRandom AZAR = new SecureRandom();
    private final Connection conexion;

    public UsuarioDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public java.util.List<Usuario> listar() throws SQLException {
        java.util.List<Usuario> lista = new java.util.ArrayList<>();
        String sql = "SELECT id_usuario, nombre_usuario FROM usuario ORDER BY nombre_usuario";
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                lista.add(new Usuario(filas.getInt(1), filas.getString(2)));
            }
        }
        return lista;
    }

    public void registrar(String nombre, char[] clave) throws SQLException {
        if (nombre == null || nombre.trim().isEmpty() || clave == null || clave.length == 0) {
            throw new IllegalArgumentException("El nombre y la contraseña son obligatorios.");
        }
        // Guardamos una sal distinta por usuario para que dos claves iguales no generen el mismo hash.
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        Base64.Encoder encoder = Base64.getEncoder();
        String hash = "pbkdf2-sha256$" + ITERACIONES + "$" + encoder.encodeToString(sal)
                + "$" + encoder.encodeToString(derivar(clave, sal, ITERACIONES));
        String sql = "INSERT INTO usuario (nombre_usuario, password_hash) VALUES (?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre.trim());
            consulta.setString(2, hash);
            consulta.executeUpdate();
        }
    }

    // Devolvemos Optional.empty() si el usuario no existe o la clave falla. El controlador convierte ese resultado en un error de acceso que muestra la vista.
    public Optional<Usuario> autenticar(String nombre, char[] clave) throws SQLException {
        if (nombre == null || clave == null || clave.length == 0) {
            return Optional.empty();
        }
        String sql = "SELECT id_usuario, nombre_usuario, password_hash FROM usuario WHERE nombre_usuario = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre.trim());
            try (ResultSet fila = consulta.executeQuery()) {
                if (fila.next() && coincide(clave, fila.getString("password_hash"))) {
                    return Optional.of(new Usuario(fila.getInt("id_usuario"), fila.getString("nombre_usuario")));
                }
                return Optional.empty();
            }
        }
    }

    // Recuperamos la sal y las iteraciones guardadas para calcular el hash de la clave introducida y compararlo con el original.
    private static boolean coincide(char[] clave, String hash) {
        if (hash == null) {
            return false;
        }
        String[] campos = hash.split("\\$", -1);
        if (campos.length != 4 || !"pbkdf2-sha256".equals(campos[0])) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(campos[1]);
            byte[] sal = Base64.getDecoder().decode(campos[2]);
            byte[] esperado = Base64.getDecoder().decode(campos[3]);
            return iteraciones > 0 && iteraciones <= 2000000 && sal.length == 16 && esperado.length == 32
                    && MessageDigest.isEqual(esperado, derivar(clave, sal, iteraciones));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivar(char[] clave, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, iteraciones, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo procesar la contraseña.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
