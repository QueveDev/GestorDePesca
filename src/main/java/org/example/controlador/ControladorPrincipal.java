package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class ControladorPrincipal {
    private Usuario usuario;
    private UsuarioDAO usuarios() throws SQLException { return new UsuarioDAO(ConexionBD.getConnection()); }
    private SitioDAO sitios() throws SQLException { return new SitioDAO(ConexionBD.getConnection()); }
    private FavoritoDAO favoritos() throws SQLException { return new FavoritoDAO(ConexionBD.getConnection()); }
    private CapturaDAO capturas() throws SQLException { return new CapturaDAO(ConexionBD.getConnection()); }

    public void acceder(String nombre, char[] clave, boolean registro) throws SQLException {
        try {
            if (registro) usuarios().registrar(nombre, clave);
            else usuario = usuarios().autenticar(nombre, clave)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario o contraseña incorrectos."));
        } finally {
            Arrays.fill(clave, (char) 0);
        }
    }

    public Usuario usuario() { return usuario; }
    public void salir() { usuario = null; }
    public List<Usuario> pescadores() throws SQLException { return usuarios().listar(); }
    public List<Sitio> listar(boolean favoritosSolo) throws SQLException {
        return favoritosSolo ? favoritos().listarPorUsuario(usuario.getIdUsuario()) : sitios().listarTodos();
    }
    public void guardar(Sitio seleccionado, String nombre, String lugar) throws SQLException {
        if (seleccionado == null) sitios().crear(usuario.getIdUsuario(), nombre, lugar);
        else if (!sitios().modificar(seleccionado.getIdSitio(), usuario.getIdUsuario(), nombre, lugar))
            throw new IllegalArgumentException("Solo puedes modificar tus propios sitios.");
    }
    public void borrar(Sitio sitio) throws SQLException {
        if (!sitios().borrar(sitio.getIdSitio(), usuario.getIdUsuario()))
            throw new IllegalArgumentException("Solo puedes borrar tus propios sitios.");
    }
    public void favorito(Sitio sitio, boolean quitar) throws SQLException {
        if (quitar) favoritos().quitar(usuario.getIdUsuario(), sitio.getIdSitio());
        else favoritos().marcar(usuario.getIdUsuario(), sitio.getIdSitio());
    }
    public void registrar(Captura captura) throws SQLException { capturas().registrar(captura); }
    public List<Captura> consultar(Usuario pescador) throws SQLException {
        return capturas().listarPorUsuario(pescador.getIdUsuario());
    }
}
