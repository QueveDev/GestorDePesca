package org.example.modelo;

public class Sitio {
    private final int idSitio;
    private final int idUsuario;
    private final String nombre;
    private final String ubicacion;

    public Sitio(int idSitio, int idUsuario, String nombre, String ubicacion) {
        this.idSitio = idSitio;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
    }

    public int getIdSitio() {
        return idSitio;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }
    @Override public String toString() { return nombre + " (" + ubicacion + ")"; }
}
