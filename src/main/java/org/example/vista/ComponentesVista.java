package org.example.vista;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Screen;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.*;
import org.example.modelo.*;
import java.sql.SQLException;

class ComponentesVista {
    final Stage ventana;

    ComponentesVista(Stage ventana) { this.ventana = ventana; }

    interface Accion { void ejecutar() throws SQLException; }

    Button boton(String texto, Accion accion) {
        Button boton = new Button(texto);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setOnAction(e -> {
            try {
                accion.ejecutar();
            } catch (SQLException | IllegalArgumentException ex) {
                aviso(Alert.AlertType.ERROR, ex.getMessage());
            }
        });
        return boton;
    }

    void aviso(Alert.AlertType tipo, String texto) {
        Alert aviso = new Alert(tipo, texto, ButtonType.OK);
        aviso.initOwner(ventana);
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private static final String ESTILO = """
        .root { -fx-font-family: "Segoe UI"; -fx-font-size: 14px; -fx-base: white;
                -fx-background-color: #edf4f1; -fx-accent: #186c62; -fx-focus-color: #18776b; }
        .scroll-pane, .scroll-pane > .viewport { -fx-background: #edf4f1; -fx-background-color: #edf4f1; }
        .pagina { -fx-padding: 16; -fx-spacing: 14; }
        .tarjeta { -fx-padding: 18; -fx-spacing: 12; -fx-background-color: white; -fx-background-radius: 16; }
        .titulo { -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #163f3c; }
        .campo { -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #385752; }
        .cabecera { -fx-background-color: #123f40; -fx-padding: 18 20; -fx-spacing: 4; }
        .marca { -fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: white; }
        .cuenta { -fx-text-fill: #c4e7df; }
        .button { -fx-background-radius: 9; -fx-min-height: 38; -fx-background-color: #e2efea; -fx-text-fill: #174e47; -fx-font-weight: bold; }
        .button:hover { -fx-background-color: #d1e6de; }
        .button.principal { -fx-background-color: #176b60; -fx-text-fill: white; }
        .button.principal:hover { -fx-background-color: #10584e; }
        .button:focused { -fx-border-color: #27857b; -fx-border-radius: 9; }
        .text-field, .combo-box, .date-picker { -fx-min-height: 38; }
        .list-view { -fx-background-insets: 0; -fx-padding: 2; }
        .list-cell:filled { -fx-padding: 9; }
        .tab-pane > .tab-header-area > .tab-header-background { -fx-background-color: white; }
        .tab { -fx-background-color: #e2efea; -fx-padding: 8 14; }
        .tab:selected { -fx-background-color: #176b60; }
        .tab:selected .tab-label { -fx-text-fill: white; }
        """;

    void mostrar(Parent raiz) {
        Scene escena = ventana.getScene();
        if (escena == null) {
            double alto = Math.min(780, Screen.getPrimary().getVisualBounds().getHeight() - 70);
            escena = new Scene(raiz, 450, alto);
            escena.getStylesheets().add("data:text/css;base64," +
                    Base64.getEncoder().encodeToString(ESTILO.getBytes(StandardCharsets.UTF_8)));
            ventana.setScene(escena);
        } else {
            escena.setRoot(raiz);
        }
    }

    VBox cabecera(String usuario) {
        Label marca = new Label("Gestor de pesca");
        marca.getStyleClass().add("marca");
        VBox banda = new VBox(marca);
        banda.getStyleClass().add("cabecera");
        if (usuario != null) {
            Label cuenta = new Label(usuario);
            cuenta.getStyleClass().add("cuenta");
            banda.getChildren().add(cuenta);
        }
        return banda;
    }

    VBox tarjeta(String titulo, Node... elementos) {
        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("titulo");
        VBox caja = new VBox(etiqueta);
        caja.getStyleClass().add("tarjeta");
        caja.getChildren().addAll(elementos);
        return caja;
    }

    VBox campo(String texto, Control entrada) {
        Label etiqueta = new Label(texto);
        etiqueta.setLabelFor(entrada);
        etiqueta.getStyleClass().add("campo");
        entrada.setMinWidth(0);
        entrada.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, etiqueta, entrada);
    }

    ScrollPane pagina(Node... tarjetas) {
        VBox columna = new VBox(tarjetas);
        columna.getStyleClass().add("pagina");
        columna.setMaxWidth(620);
        StackPane centro = new StackPane(columna);
        centro.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(centro);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }
}
