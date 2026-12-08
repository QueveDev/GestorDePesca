package org.example.vista;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.*;
import javafx.collections.ObservableList;
import org.example.modelo.*;
import java.sql.SQLException;
import java.util.List;

class VistaSitios extends ComponentesVista {
    private ListView<Sitio> sitios;
    private CheckBox soloFavoritos;
    private final ObservableList<Sitio> lugares;
    private final ControladorSitios control;

    VistaSitios(Stage ventana, ControladorSitios control, ObservableList<Sitio> lugares) {
        super(ventana);
        this.control = control;
        this.lugares = lugares;
    }

    private Sitio seleccionado() {
        Sitio sitio = sitios.getSelectionModel().getSelectedItem();
        if (sitio == null) throw new IllegalArgumentException("Selecciona un sitio.");
        return sitio;
    }

    // El selector de capturas necesita todos los sitios, aunque en esta pantalla tengamos activado el filtro de favoritos.
    void actualizarSitios() throws SQLException {
        List<Sitio> todos = control.listar(false);
        lugares.setAll(todos);
        sitios.getItems().setAll(soloFavoritos.isSelected() ? control.listar(true) : todos);
    }

    ScrollPane pantallaSitios() {
        sitios = new ListView<>();
        soloFavoritos = new CheckBox("Solo mis favoritos");
        CheckBox marcarAlCrear = new CheckBox("Marcar también como favorito");
        TextField nombre = new TextField();
        nombre.setPromptText("Nombre del sitio");
        TextField ubicacion = new TextField();
        ubicacion.setPromptText("Ubicación");
        sitios.getSelectionModel().selectedItemProperty().addListener((o, anterior, sitio) -> {
            if (sitio != null) {
                nombre.setText(sitio.getNombre());
                ubicacion.setText(sitio.getUbicacion());
            }
            marcarAlCrear.setDisable(sitio != null);
        });
        soloFavoritos.setOnAction(e -> {
            try { actualizarSitios(); } catch (SQLException ex) { aviso(Alert.AlertType.ERROR, ex.getMessage()); }
        });
        Button crear = boton("Crear", () -> {
            control.guardar(null, nombre.getText(), ubicacion.getText(), marcarAlCrear.isSelected());
            actualizarSitios();
        });
        Button editar = boton("Guardar cambios", () -> {
            control.guardar(seleccionado(), nombre.getText(), ubicacion.getText());
            actualizarSitios();
        });
        Button borrar = boton("Borrar", () -> {
            Sitio actual = seleccionado();
            Alert pregunta = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar " + actual.getNombre() + "?");
            if (pregunta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                control.borrar(actual);
                actualizarSitios();
            }
        });
        sitios.setPrefHeight(220);
        sitios.setPlaceholder(new Label("Sin sitios para mostrar"));
        crear.getStyleClass().add("principal");
        return pagina(tarjeta("Sitios de pesca", soloFavoritos, sitios,
                boton("Marcar favorito", () -> control.favorito(seleccionado(), false)),
                boton("Quitar favorito", () -> { control.favorito(seleccionado(), true); actualizarSitios(); })),
                tarjeta("Gestionar sitio", campo("Nombre", nombre), campo("Ubicación", ubicacion),
                        marcarAlCrear, crear, editar, borrar));
    }
}
