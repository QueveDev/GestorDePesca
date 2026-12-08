package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;
import java.util.List;

public class ControladorSitios {
    private final ControladorAcceso acceso;

    public ControladorSitios(ControladorAcceso acceso) {
        this.acceso = acceso;
    }

    private SitioDAO sitios() throws SQLException { return new SitioDAO(ConexionBD.getConnection()); }
    private FavoritoDAO favoritos() throws SQLException { return new FavoritoDAO(ConexionBD.getConnection()); }
    // La lista general es compartida. Para ver solo los favoritos pasamos al DAO el identificador de quien ha entrado.
    public List<Sitio> listar(boolean favoritosSolo) throws SQLException {
        return favoritosSolo ? favoritos().listarPorUsuario(acceso.usuario().getIdUsuario()) : sitios().listarTodos();
    }
    // El formulario sirve para las dos operaciones. Si no hay sitio seleccionado, creamos uno a nombre del usuario actual.
    public void guardar(Sitio seleccionado, String nombre, String lugar) throws SQLException {
        if (seleccionado == null) sitios().crear(acceso.usuario().getIdUsuario(), nombre, lugar);
        else if (!sitios().modificar(seleccionado.getIdSitio(), acceso.usuario().getIdUsuario(), nombre, lugar))
            throw new IllegalArgumentException("Solo puedes modificar tus propios sitios.");
    }
    public void borrar(Sitio sitio) throws SQLException {
        if (!sitios().borrar(sitio.getIdSitio(), acceso.usuario().getIdUsuario()))
            throw new IllegalArgumentException("Solo puedes borrar tus propios sitios.");
    }
    public void favorito(Sitio sitio, boolean quitar) throws SQLException {
        if (quitar) favoritos().quitar(acceso.usuario().getIdUsuario(), sitio.getIdSitio());
        else favoritos().marcar(acceso.usuario().getIdUsuario(), sitio.getIdSitio());
    }
}
