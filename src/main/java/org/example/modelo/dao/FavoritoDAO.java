package org.example.modelo.dao;

import org.example.modelo.Sitio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FavoritoDAO {
    private final Connection conexion;

    public FavoritoDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // La clave de la tabla combina usuario y sitio. Si se pulsa dos veces, la consulta mantiene una sola fila para ese favorito.
    public void marcar(int idUsuario, int idSitio) throws SQLException {
        String sql = "INSERT INTO favorito (id_usuario, id_sitio) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE id_sitio = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setInt(2, idSitio);
            consulta.setInt(3, idSitio);
            consulta.executeUpdate();
        }
    }

    public boolean quitar(int idUsuario, int idSitio) throws SQLException {
        String sql = "DELETE FROM favorito WHERE id_usuario = ? AND id_sitio = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setInt(2, idSitio);
            return consulta.executeUpdate() > 0;
        }
    }

    public List<Sitio> listarPorUsuario(int idUsuario) throws SQLException {
        // El favorito guarda los dos identificadores. Con el JOIN recuperamos el nombre y la ubicación del sitio.
        String sql = "SELECT s.id_sitio, s.id_usuario, s.nombre, s.ubicacion "
                + "FROM favorito f JOIN sitio s ON s.id_sitio = f.id_sitio "
                + "WHERE f.id_usuario = ? ORDER BY s.nombre, s.id_sitio";
        List<Sitio> sitios = new ArrayList<>();
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            try (ResultSet filas = consulta.executeQuery()) {
                while (filas.next()) {
                    sitios.add(new Sitio(filas.getInt("id_sitio"), filas.getInt("id_usuario"),
                            filas.getString("nombre"), filas.getString("ubicacion")));
                }
            }
        }
        return sitios;
    }
}
