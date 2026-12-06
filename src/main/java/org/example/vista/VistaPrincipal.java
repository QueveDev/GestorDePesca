package org.example.vista;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.ControladorPrincipal;
import org.example.modelo.*;
import org.example.modelo.conexion.ConexionBD;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class VistaPrincipal extends Application {
    private final ControladorPrincipal control = new ControladorPrincipal();
    private Stage ventana;
    private ListView<Sitio> sitios;
    private ComboBox<Sitio> lugar;
    private CheckBox soloFavoritos;

    @Override public void start(Stage stage) {
        ventana = stage;
        ventana.setTitle("Gestor de pesca");
        acceso();
        ventana.show();
    }

    private interface Accion { void ejecutar() throws SQLException; }

    private Button boton(String texto, Accion accion) {
        Button boton = new Button(texto);
        boton.setOnAction(e -> {
            try {
                accion.ejecutar();
            } catch (SQLException | IllegalArgumentException ex) {
                aviso(Alert.AlertType.ERROR, ex.getMessage());
            }
        });
        return boton;
    }

    private void aviso(Alert.AlertType tipo, String texto) {
        Alert aviso = new Alert(tipo, texto, ButtonType.OK);
        aviso.initOwner(ventana);
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private VBox panel(javafx.scene.Node... nodos) {
        VBox caja = new VBox(12, nodos);
        caja.setPadding(new Insets(20));
        return caja;
    }

    private void acceso() {
        TextField nombre = new TextField();
        PasswordField clave = new PasswordField();
        Button entrar = boton("Entrar", () -> {
            control.acceder(nombre.getText(), clave.getText().toCharArray(), false);
            principal();
        });
        entrar.setDefaultButton(true);
        Button registro = boton("Registrarse", () -> {
            control.acceder(nombre.getText(), clave.getText().toCharArray(), true);
            clave.clear();
            aviso(Alert.AlertType.INFORMATION, "Cuenta creada. Ya puedes entrar.");
        });
        ventana.setScene(new Scene(panel(new Label("Usuario"), nombre, new Label("Contraseña"), clave,
                new HBox(10, entrar, registro)), 430, 260));
    }

    private void principal() throws SQLException {
        lugar = new ComboBox<>();
        Tab sitiosTab = new Tab("Sitios y favoritos", pantallaSitios());
        Tab capturasTab = new Tab("Capturas", pantallaCapturas());
        actualizarSitios();
        TabPane tabs = new TabPane(sitiosTab, capturasTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        ventana.setScene(new Scene(panel(new HBox(20, new Label(control.usuario().getNombreUsuario()),
                boton("Cerrar sesión", () -> { control.salir(); acceso(); })), tabs), 900, 600));
    }

    private Sitio seleccionado() {
        Sitio sitio = sitios.getSelectionModel().getSelectedItem();
        if (sitio == null) throw new IllegalArgumentException("Selecciona un sitio.");
        return sitio;
    }

    private void actualizarSitios() throws SQLException {
        List<Sitio> todos = control.listar(false);
        lugar.getItems().setAll(todos);
        sitios.getItems().setAll(soloFavoritos.isSelected() ? control.listar(true) : todos);
    }

    private VBox pantallaSitios() {
        sitios = new ListView<>();
        soloFavoritos = new CheckBox("Solo mis favoritos");
        TextField nombre = new TextField();
        nombre.setPromptText("Nombre del sitio");
        TextField ubicacion = new TextField();
        ubicacion.setPromptText("Ubicación");
        sitios.getSelectionModel().selectedItemProperty().addListener((o, anterior, sitio) -> {
            if (sitio != null) {
                nombre.setText(sitio.getNombre());
                ubicacion.setText(sitio.getUbicacion());
            }
        });
        soloFavoritos.setOnAction(e -> {
            try { actualizarSitios(); } catch (SQLException ex) { aviso(Alert.AlertType.ERROR, ex.getMessage()); }
        });
        Button crear = boton("Crear", () -> {
            control.guardar(null, nombre.getText(), ubicacion.getText());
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
        return panel(soloFavoritos, sitios, new HBox(8, nombre, ubicacion),
                new HBox(8, crear, editar, borrar),
                new HBox(8, boton("Marcar favorito", () -> control.favorito(seleccionado(), false)),
                        boton("Quitar favorito", () -> { control.favorito(seleccionado(), true); actualizarSitios(); })));
    }

    private VBox pantallaCapturas() throws SQLException {
        ComboBox<Usuario> pescador = new ComboBox<>();
        pescador.getItems().setAll(control.pescadores());
        pescador.setValue(control.usuario());
        TextField especie = new TextField();
        TextField talla = new TextField();
        TextField peso = new TextField();
        TextField cebo = new TextField();
        DatePicker fecha = new DatePicker(LocalDate.now());
        fecha.setEditable(false);
        ListView<String> lista = new ListView<>();
        TextField filtro = new TextField();
        filtro.setPromptText("Filtrar por especie");
        ComboBox<Sitio> filtroSitio = new ComboBox<>();
        filtroSitio.setPromptText("Todos los sitios");
        filtroSitio.setItems(lugar.getItems());
        Accion consultar = () -> {
            lista.getItems().clear();
            for (Captura c : control.consultar(pescador.getValue())) {
                if (!filtro.getText().trim().isEmpty() && !c.getEspecie().equalsIgnoreCase(filtro.getText().trim())) continue;
                if (filtroSitio.getValue() != null && filtroSitio.getValue().getIdSitio() != c.getIdSitio()) continue;
                String sitio = lugar.getItems().stream().filter(s -> s.getIdSitio() == c.getIdSitio())
                        .map(Sitio::getNombre).findFirst().orElse("Sitio " + c.getIdSitio());
                lista.getItems().add(c.getFecha() + " · " + c.getEspecie() + " · " + sitio + " · "
                        + c.getTallaCm() + " cm · " + c.getPesoKg() + " kg · " + c.getCebo());
            }
        };
        Button guardar = boton("Registrar captura", () -> {
            if (lugar.getValue() == null || fecha.getValue() == null || especie.getText().trim().isEmpty())
                throw new IllegalArgumentException("Indica el sitio, la fecha y la especie.");
            control.registrar(new Captura(control.usuario().getIdUsuario(), lugar.getValue().getIdSitio(),
                    especie.getText().trim(), fecha.getValue(), medida(talla), medida(peso), cebo.getText().trim()));
            pescador.setValue(control.usuario());
            filtro.clear();
            filtroSitio.setValue(null);
            consultar.ejecutar();
        });
        return panel(new Label("Nueva captura"), new HBox(8, new Label("Sitio"), lugar, new Label("Fecha"), fecha),
                new HBox(8, new Label("Especie"), especie, new Label("Cebo"), cebo),
                new HBox(8, new Label("Talla (cm)"), talla, new Label("Peso (kg)"), peso, guardar),
                new Separator(), new Label("Consultar capturas de un pescador"),
                new HBox(8, pescador, filtro, filtroSitio, boton("Consultar", consultar),
                        boton("Limpiar filtros", () -> { filtro.clear(); filtroSitio.setValue(null); consultar.ejecutar(); })), lista);
    }

    private double medida(TextField campo) {
        try {
            double valor = Double.parseDouble(campo.getText().trim().replace(',', '.'));
            if (Double.isFinite(valor) && valor > 0) return valor;
        } catch (NumberFormatException ignorada) { }
        throw new IllegalArgumentException("Introduce talla y peso mayores que cero.");
    }

    @Override public void stop() throws SQLException { ConexionBD.close(); }
}
