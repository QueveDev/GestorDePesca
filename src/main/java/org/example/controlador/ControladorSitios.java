package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ControladorSitios {
    private final ControladorAcceso acceso;
    private final ProveedorConexion conexiones;

    public ControladorSitios(ControladorAcceso acceso) {
        this(acceso, ConexionBD::getConnection);
    }

    ControladorSitios(ControladorAcceso acceso, ProveedorConexion conexiones) {
        this.acceso = acceso;
        this.conexiones = conexiones;
    }

    private SitioDAO sitios() throws SQLException { return new SitioDAO(conexiones.obtener()); }
    private FavoritoDAO favoritos() throws SQLException { return new FavoritoDAO(conexiones.obtener()); }

    // La lista general es compartida. Para ver solo los favoritos pasamos al DAO el identificador de quien ha entrado.
    public List<Sitio> listar(boolean favoritosSolo) throws SQLException {
        return favoritosSolo ? favoritos().listarPorUsuario(acceso.usuario().getIdUsuario()) : sitios().listarTodos();
    }

    // El formulario sirve para las dos operaciones. Si no hay sitio seleccionado, creamos uno a nombre del usuario actual.
    public void guardar(Sitio seleccionado, String nombre, String lugar) throws SQLException {
        guardar(seleccionado, nombre, lugar, false);
    }

    public void guardar(Sitio seleccionado, String nombre, String lugar, boolean marcarFavorito)
            throws SQLException {
        if (seleccionado == null && marcarFavorito) {
            crearComoFavorito(nombre, lugar);
            return;
        }
        if (seleccionado == null) sitios().crear(acceso.usuario().getIdUsuario(), nombre, lugar);
        else if (!sitios().modificar(seleccionado.getIdSitio(), acceso.usuario().getIdUsuario(), nombre, lugar))
            throw new IllegalArgumentException("Solo puedes modificar tus propios sitios.");
    }

    private void crearComoFavorito(String nombre, String lugar) throws SQLException {
        Connection conexion = conexiones.obtener();
        boolean autoCommitOriginal = conexion.getAutoCommit();
        Throwable error = null;
        try {
            conexion.setAutoCommit(false);
            try {
                int idSitio = new SitioDAO(conexion).crearYObtenerId(
                        acceso.usuario().getIdUsuario(), nombre, lugar);
                new FavoritoDAO(conexion).marcar(acceso.usuario().getIdUsuario(), idSitio);
                conexion.commit();
            } catch (SQLException | RuntimeException ex) {
                error = ex;
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        } finally {
            try {
                conexion.setAutoCommit(autoCommitOriginal);
            } catch (SQLException errorRestauracion) {
                if (error != null) {
                    error.addSuppressed(errorRestauracion);
                } else {
                    throw errorRestauracion;
                }
            }
        }
    }

    public void borrar(Sitio sitio) throws SQLException {
        if (!sitios().borrar(sitio.getIdSitio(), acceso.usuario().getIdUsuario()))
            throw new IllegalArgumentException("Solo puedes borrar tus propios sitios.");
    }

    public void favorito(Sitio sitio, boolean quitar) throws SQLException {
        if (quitar) favoritos().quitar(acceso.usuario().getIdUsuario(), sitio.getIdSitio());
        else favoritos().marcar(acceso.usuario().getIdUsuario(), sitio.getIdSitio());
    }

    @FunctionalInterface
    interface ProveedorConexion {
        Connection obtener() throws SQLException;
    }
}
