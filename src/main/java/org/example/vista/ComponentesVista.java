package org.example.vista;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Screen;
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

    // Todas las pantallas usan este método para que los errores de validación y de base de datos se muestren del mismo modo.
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

    // La primera pantalla crea la escena y carga el CSS. Al navegar cambiamos su contenido y aprovechamos la misma ventana.
    void mostrar(Parent raiz) {
        Scene escena = ventana.getScene();
        if (escena == null) {
            double alto = Math.min(780, Screen.getPrimary().getVisualBounds().getHeight() - 70);
            escena = new Scene(raiz, 450, alto);
            escena.getStylesheets().add(ComponentesVista.class.getResource("/vista/pesca.css").toExternalForm());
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
