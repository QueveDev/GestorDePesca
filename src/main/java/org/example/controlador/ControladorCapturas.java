package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;
import java.util.List;

public class ControladorCapturas {
    private final ControladorAcceso acceso;

    public ControladorCapturas(ControladorAcceso acceso) {
        this.acceso = acceso;
    }

    private CapturaDAO capturas() throws SQLException { return new CapturaDAO(ConexionBD.getConnection()); }

    public void registrar(Captura captura) throws SQLException { capturas().registrar(captura); }
    public void actualizarCaptura(Captura captura) throws SQLException {
        // Para editar usamos el usuario de la sesión, aunque estemos consultando las capturas de otro pescador.
        if (!capturas().actualizar(acceso.usuario().getIdUsuario(), captura))
            throw new IllegalArgumentException("La captura ya no está disponible para editar.");
    }

    public void borrarCaptura(Captura captura) throws SQLException {
        if (!capturas().eliminar(acceso.usuario().getIdUsuario(), captura.getIdCaptura()))
            throw new IllegalArgumentException("La captura ya no está disponible para borrar.");
    }

    public List<CapturaDAO.ResumenEspecie> informe(Usuario pescador, String especie, Sitio sitio)
            throws SQLException {
        return capturas().informePorEspecie(pescador.getIdUsuario(), especie,
                sitio == null ? null : sitio.getIdSitio());
    }
    // El pescador elegido indica de quién queremos leer las capturas. Consultarlas no cambia la sesión.
    public List<Captura> consultar(Usuario pescador) throws SQLException {
        return capturas().listarPorUsuario(pescador.getIdUsuario());
    }
}
