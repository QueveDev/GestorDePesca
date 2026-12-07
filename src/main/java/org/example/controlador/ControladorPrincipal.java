package org.example.controlador;

import org.example.modelo.*;
import org.example.modelo.dao.*;

public class ControladorPrincipal {
    public final ControladorAcceso acceso = new ControladorAcceso();
    public final ControladorSitios sitios = new ControladorSitios(acceso);
    public final ControladorCapturas capturas = new ControladorCapturas(acceso);
}
