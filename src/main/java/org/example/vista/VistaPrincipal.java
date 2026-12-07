package org.example.vista;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Screen;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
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
        ventana.setMinWidth(340);
        ventana.setTitle("Gestor de pesca");
        acceso();
        ventana.show();
    }

    private interface Accion { void ejecutar() throws SQLException; }

    private Button boton(String texto, Accion accion) {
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

    private void aviso(Alert.AlertType tipo, String texto) {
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

    private void mostrar(Parent raiz) {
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

    private VBox cabecera(String usuario) {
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

    private VBox tarjeta(String titulo, Node... elementos) {
        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("titulo");
        VBox caja = new VBox(etiqueta);
        caja.getStyleClass().add("tarjeta");
        caja.getChildren().addAll(elementos);
        return caja;
    }

    private VBox campo(String texto, Control entrada) {
        Label etiqueta = new Label(texto);
        etiqueta.setLabelFor(entrada);
        etiqueta.getStyleClass().add("campo");
        entrada.setMinWidth(0);
        entrada.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, etiqueta, entrada);
    }

    private ScrollPane pagina(Node... tarjetas) {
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
        entrar.getStyleClass().add("principal");
        BorderPane raiz = new BorderPane(pagina(tarjeta("Iniciar sesión",
                campo("Usuario", nombre), campo("Contraseña", clave), entrar, registro)));
        raiz.setTop(cabecera(null));
        mostrar(raiz);
    }

    private void principal() throws SQLException {
        lugar = new ComboBox<>();
        Tab sitiosTab = new Tab("Sitios y favoritos", pantallaSitios());
        Tab capturasTab = new Tab("Capturas", pantallaCapturas());
        actualizarSitios();
        TabPane tabs = new TabPane(sitiosTab, capturasTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setSide(Side.BOTTOM);
        BorderPane raiz = new BorderPane(tabs);
        Button salir = boton("Salir", () -> { control.salir(); acceso(); });
        BorderPane barra = new BorderPane();
        barra.getStyleClass().add("cabecera");
        VBox identidad = cabecera(control.usuario().getNombreUsuario());
        identidad.setStyle("-fx-padding: 0;");
        barra.setLeft(identidad);
        barra.setRight(salir);
        raiz.setTop(barra);
        mostrar(raiz);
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

    private ScrollPane pantallaSitios() {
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
        sitios.setPrefHeight(220);
        sitios.setPlaceholder(new Label("Sin sitios para mostrar"));
        crear.getStyleClass().add("principal");
        return pagina(tarjeta("Sitios de pesca", soloFavoritos, sitios,
                boton("Marcar favorito", () -> control.favorito(seleccionado(), false)),
                boton("Quitar favorito", () -> { control.favorito(seleccionado(), true); actualizarSitios(); })),
                tarjeta("Gestionar sitio", campo("Nombre", nombre), campo("Ubicación", ubicacion),
                        crear, editar, borrar));
    }

    private ScrollPane pantallaCapturas() throws SQLException {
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
        guardar.getStyleClass().add("principal");
        lista.setPrefHeight(240);
        lista.setPlaceholder(new Label("Sin capturas para mostrar"));
        lista.setCellFactory(v -> new ListCell<String>() {
            { setWrapText(true); prefWidthProperty().bind(v.widthProperty().subtract(24)); }
            @Override protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(vacia ? null : texto);
            }
        });
        return pagina(tarjeta("Nueva captura", campo("Sitio", lugar), campo("Fecha", fecha),
                        campo("Especie", especie), campo("Cebo", cebo), campo("Talla (cm)", talla),
                        campo("Peso (kg)", peso), guardar),
                tarjeta("Historial de capturas", campo("Pescador", pescador), campo("Especie", filtro),
                        campo("Sitio", filtroSitio), boton("Consultar", consultar),
                        boton("Limpiar filtros", () -> { filtro.clear(); filtroSitio.setValue(null); consultar.ejecutar(); }),
                        lista));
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
