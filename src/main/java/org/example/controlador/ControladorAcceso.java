package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class ControladorAcceso {
    private Usuario usuario;
    private UsuarioDAO usuarios() throws SQLException { return new UsuarioDAO(ConexionBD.getConnection()); }
    // El registro crea la cuenta. Al iniciar sesión guardamos el Usuario que devuelve el DAO para usarlo en las siguientes pantallas.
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
}
