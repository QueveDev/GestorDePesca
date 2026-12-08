package org.example.modelo.dao;

import org.example.modelo.Sitio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SitioDAO {
    private final Connection conexion;

    public SitioDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public void crear(int idUsuario, String nombre, String ubicacion) throws SQLException {
        crearYObtenerId(idUsuario, nombre, ubicacion);
    }

    public int crearYObtenerId(int idUsuario, String nombre, String ubicacion) throws SQLException {
        String sql = "INSERT INTO sitio (id_usuario, nombre, ubicacion) VALUES (?, ?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            consulta.setInt(1, idUsuario);
            consulta.setString(2, textoObligatorio(nombre));
            consulta.setString(3, textoObligatorio(ubicacion));
            consulta.executeUpdate();
            try (ResultSet claves = consulta.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el identificador del sitio creado.");
    }

    public boolean modificar(int idSitio, int idUsuario, String nombre, String ubicacion) throws SQLException {
        // Comprobamos también el propietario: todos ven los sitios, pero cada usuario solo edita los suyos.
        String sql = "UPDATE sitio SET nombre = ?, ubicacion = ? WHERE id_sitio = ? AND id_usuario = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, textoObligatorio(nombre));
            consulta.setString(2, textoObligatorio(ubicacion));
            consulta.setInt(3, idSitio);
            consulta.setInt(4, idUsuario);
            return consulta.executeUpdate() == 1;
        }
    }

    public boolean borrar(int idSitio, int idUsuario) throws SQLException {
        String sql = "DELETE FROM sitio WHERE id_sitio = ? AND id_usuario = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idSitio);
            consulta.setInt(2, idUsuario);
            return consulta.executeUpdate() == 1;
        }
    }

    // Aplicamos la misma validación al crear y al editar para que ni el nombre ni la ubicación queden en blanco.
    private String textoObligatorio(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre y la ubicación son obligatorios.");
        }
        return texto.trim();
    }

    public List<Sitio> listarTodos() throws SQLException {
        String sql = "SELECT id_sitio, id_usuario, nombre, ubicacion FROM sitio ORDER BY nombre, id_sitio";
        List<Sitio> sitios = new ArrayList<>();
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                Sitio sitio = new Sitio(filas.getInt("id_sitio"), filas.getInt("id_usuario"),
                        filas.getString("nombre"), filas.getString("ubicacion"));
                sitios.add(sitio);
            }
        }
        return sitios;
    }
}
