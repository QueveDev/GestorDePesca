package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;

public class ControladorPrincipal {
    // Sitios y capturas reciben el mismo controlador de acceso para saber quién ha iniciado sesión.
    public final ControladorAcceso acceso = new ControladorAcceso();
    public final ControladorSitios sitios = new ControladorSitios(acceso);
    public final ControladorCapturas capturas = new ControladorCapturas(acceso);
}
