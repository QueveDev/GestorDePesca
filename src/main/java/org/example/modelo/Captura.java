package org.example.modelo;

import java.time.LocalDate;

public class Captura {
    private final int idCaptura;
    private final int idUsuario;
    private final int idSitio;
    private final String especie;
    private final LocalDate fecha;
    private final double tallaCm;
    private final double pesoKg;
    private final String cebo;

    // Usamos este constructor al registrar una captura. MySQL le asignará su identificador al insertarla.
    public Captura(int idUsuario, int idSitio, String especie, LocalDate fecha,
                   double tallaCm, double pesoKg, String cebo) {
        this(0, idUsuario, idSitio, especie, fecha, tallaCm, pesoKg, cebo);
    }

    public Captura(int idCaptura, int idUsuario, int idSitio, String especie,
                   LocalDate fecha, double tallaCm, double pesoKg, String cebo) {
        this.idCaptura = idCaptura;
        this.idUsuario = idUsuario;
        this.idSitio = idSitio;
        this.especie = especie;
        this.fecha = fecha;
        this.tallaCm = tallaCm;
        this.pesoKg = pesoKg;
        this.cebo = cebo;
    }

    public int getIdCaptura() {
        return idCaptura;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdSitio() {
        return idSitio;
    }

    public String getEspecie() {
        return especie;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getTallaCm() {
        return tallaCm;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public String getCebo() {
        return cebo;
    }
}
