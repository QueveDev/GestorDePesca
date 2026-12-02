package org.example.modelo.dao;

import org.example.modelo.Captura;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CapturaDAO {
    private final Connection conexion;

    public CapturaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public void registrar(Captura captura) throws SQLException {
        String sql = "INSERT INTO captura (id_usuario, id_sitio, especie, fecha, talla_cm, peso_kg, cebo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, captura.getIdUsuario());
            consulta.setInt(2, captura.getIdSitio());
            consulta.setString(3, captura.getEspecie());
            consulta.setDate(4, Date.valueOf(captura.getFecha()));
            consulta.setDouble(5, captura.getTallaCm());
            consulta.setDouble(6, captura.getPesoKg());
            consulta.setString(7, captura.getCebo());
            consulta.executeUpdate();
        }
    }

    public List<Captura> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT id_captura, id_usuario, id_sitio, especie, fecha, talla_cm, peso_kg, cebo "
                + "FROM captura WHERE id_usuario = ? ORDER BY fecha DESC, id_captura DESC";
        List<Captura> capturas = new ArrayList<>();

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            try (ResultSet filas = consulta.executeQuery()) {
                while (filas.next()) {
                    Captura captura = new Captura(
                            filas.getInt("id_captura"),
                            filas.getInt("id_usuario"),
                            filas.getInt("id_sitio"),
                            filas.getString("especie"),
                            filas.getDate("fecha").toLocalDate(),
                            filas.getDouble("talla_cm"),
                            filas.getDouble("peso_kg"),
                            filas.getString("cebo"));
                    capturas.add(captura);
                }
            }
        }
        return capturas;
    }
}
