package org.example.modelo.dao;

import org.example.modelo.Captura;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CapturaDAO {
    private static final String CONSULTA_USUARIO =
            "SELECT id_captura, id_usuario, id_sitio, especie, fecha, talla_cm, peso_kg, cebo "
                    + "FROM captura WHERE id_usuario = ?";
    private static final String ORDEN = " ORDER BY fecha DESC, id_captura DESC";

    private final Connection conexion;

    public CapturaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public void registrar(Captura captura) throws SQLException {
        String sql = "INSERT INTO captura (id_usuario, id_sitio, especie, fecha, talla_cm, peso_kg, cebo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            // Cada ? del INSERT recibe un dato de la captura. En JDBC las posiciones empiezan en 1.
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

    // executeUpdate devuelve el número de filas afectadas. Esperamos una porque buscamos por captura y propietario.
    public boolean actualizar(int idUsuario, Captura captura) throws SQLException {
        String sql = "UPDATE captura SET id_sitio = ?, especie = ?, fecha = ?, "
                + "talla_cm = ?, peso_kg = ?, cebo = ? WHERE id_captura = ? AND id_usuario = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, captura.getIdSitio());
            consulta.setString(2, captura.getEspecie());
            consulta.setDate(3, Date.valueOf(captura.getFecha()));
            consulta.setDouble(4, captura.getTallaCm());
            consulta.setDouble(5, captura.getPesoKg());
            consulta.setString(6, captura.getCebo());
            consulta.setInt(7, captura.getIdCaptura());
            consulta.setInt(8, idUsuario);
            return consulta.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int idUsuario, int idCaptura) throws SQLException {
        String sql = "DELETE FROM captura WHERE id_usuario = ? AND id_captura = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setInt(2, idCaptura);
            return consulta.executeUpdate() == 1;
        }
    }

    public List<Captura> listarPorUsuario(int idUsuario) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(CONSULTA_USUARIO + ORDEN)) {
            consulta.setInt(1, idUsuario);
            return leerCapturas(consulta);
        }
    }

    public record ResumenEspecie(String especie, long cantidad, BigDecimal pesoMaximoKg,
                                 BigDecimal pesoMedioKg) {}

    public List<ResumenEspecie> informePorEspecie(int idUsuario, String especie, Integer idSitio)
            throws SQLException {
        String sql = "SELECT especie, COUNT(*) AS cantidad, MAX(peso_kg) AS peso_maximo, "
                + "AVG(peso_kg) AS peso_medio "
                + "FROM captura WHERE id_usuario = ?";
        String filtro = especie == null ? "" : especie.trim();
        if (!filtro.isEmpty()) sql += " AND especie = ?";
        if (idSitio != null) sql += " AND id_sitio = ?";
        // Agrupamos después de filtrar: cada fila del informe resume una especie.
        sql += " GROUP BY especie ORDER BY cantidad DESC, especie";

        List<ResumenEspecie> resumen = new ArrayList<>();
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            // El primer parámetro es el usuario. Si omitimos la especie, el sitio ocupa la posición 2.
            int parametro = 2;
            if (!filtro.isEmpty()) consulta.setString(parametro++, filtro);
            if (idSitio != null) consulta.setInt(parametro, idSitio);
            try (ResultSet filas = consulta.executeQuery()) {
                while (filas.next()) {
                    resumen.add(new ResumenEspecie(filas.getString("especie"),
                            filas.getLong("cantidad"), filas.getBigDecimal("peso_maximo"),
                            filas.getBigDecimal("peso_medio")));
                }
            }
        }
        return resumen;
    }

    public List<Captura> listarPorEspecie(int idUsuario, String especie) throws SQLException {
        String sql = CONSULTA_USUARIO + " AND especie = ?" + ORDEN;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setString(2, especie);
            return leerCapturas(consulta);
        }
    }

    public List<Captura> listarPorSitio(int idUsuario, int idSitio) throws SQLException {
        String sql = CONSULTA_USUARIO + " AND id_sitio = ?" + ORDEN;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setInt(2, idSitio);
            return leerCapturas(consulta);
        }
    }

    // Las consultas por usuario, especie y sitio devuelven las mismas columnas. Aquí convertimos cada fila en un objeto Captura.
    private List<Captura> leerCapturas(PreparedStatement consulta) throws SQLException {
        List<Captura> capturas = new ArrayList<>();
        // El ResultSet empieza antes de la primera fila. Con next() avanzamos y comprobamos si queda otra captura.
        try (ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                capturas.add(new Captura(
                        filas.getInt("id_captura"), filas.getInt("id_usuario"), filas.getInt("id_sitio"),
                        filas.getString("especie"), filas.getDate("fecha").toLocalDate(),
                        filas.getDouble("talla_cm"), filas.getDouble("peso_kg"), filas.getString("cebo")));
            }
        }
        return capturas;
    }
}
