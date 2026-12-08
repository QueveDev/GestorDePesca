package org.example.vista;

import javafx.application.Application;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.*;
import javafx.collections.FXCollections;
import org.example.modelo.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;

public class VistaPrincipal extends Application {
    private final ControladorPrincipal control = new ControladorPrincipal();
    private Stage ventana;
    private ComponentesVista componentes;

    @Override public void start(Stage stage) {
        ventana = stage;
        ventana.setMinWidth(340);
        ventana.setTitle("Gestor de pesca");
        componentes = new ComponentesVista(stage);
        acceso();
        ventana.show();
    }

    private void acceso() {
        new VistaAcceso(ventana, control.acceso).abrir(this::principal);
    }

    private void principal() throws SQLException {
        // Las dos pantallas comparten la lista: al actualizar los sitios también cambian las opciones al registrar una captura.
        var lugares = FXCollections.<Sitio>observableArrayList();
        var sitios = new VistaSitios(ventana, control.sitios, lugares);
        var capturas = new VistaCapturas(ventana, control.capturas, control.acceso, lugares);
        Tab sitiosTab = new Tab("Sitios y favoritos", sitios.pantallaSitios());
        sitios.actualizarSitios();
        Tab capturasTab = new Tab("Capturas", capturas.pantallaCapturas());
        TabPane tabs = new TabPane(sitiosTab, capturasTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setSide(Side.BOTTOM);
        BorderPane raiz = new BorderPane(tabs);
        Button salir = componentes.boton("Salir", () -> { control.acceso.salir(); acceso(); });
        BorderPane barra = new BorderPane();
        barra.getStyleClass().add("cabecera");
        VBox identidad = componentes.cabecera(control.acceso.usuario().getNombreUsuario());
        identidad.getStyleClass().add("identidad");
        barra.setLeft(identidad);
        barra.setRight(salir);
        raiz.setTop(barra);
        componentes.mostrar(raiz);
    }

    @Override public void stop() throws SQLException { ConexionBD.close(); }
}
