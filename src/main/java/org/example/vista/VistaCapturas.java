package org.example.vista;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.*;
import javafx.collections.ObservableList;
import org.example.modelo.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

class VistaCapturas extends ComponentesVista {
    private final ControladorCapturas control;
    private final ControladorAcceso acceso;
    private final ComboBox<Sitio> lugar;

    VistaCapturas(Stage ventana, ControladorCapturas control, ControladorAcceso acceso,
                  ObservableList<Sitio> lugares) {
        super(ventana);
        this.control = control;
        this.acceso = acceso;
        this.lugar = new ComboBox<>(lugares);
    }

    ScrollPane pantallaCapturas() throws SQLException {
        ComboBox<Usuario> pescador = new ComboBox<>();
        pescador.getItems().setAll(acceso.pescadores());
        pescador.setValue(acceso.usuario());
        TextField especie = new TextField();
        TextField talla = new TextField();
        TextField peso = new TextField();
        TextField cebo = new TextField();
        DatePicker fecha = new DatePicker(LocalDate.now());
        fecha.setEditable(false);
        ListView<Captura> lista = new ListView<>();
        TextField filtro = new TextField();
        filtro.setPromptText("Filtrar por especie");
        ComboBox<Sitio> filtroSitio = new ComboBox<>();
        filtroSitio.setPromptText("Todos los sitios");
        filtroSitio.setItems(lugar.getItems());
        var resumen = javafx.collections.FXCollections.<org.example.modelo.dao.CapturaDAO.ResumenEspecie>observableArrayList();
        TextArea informe = new TextArea();
        informe.setEditable(false);
        informe.setWrapText(true);
        informe.setPrefRowCount(4);
        // Filtramos el historial en Java. Para el resumen, el DAO aplica esos mismos filtros en SQL y agrupa por especie.
        Accion consultar = () -> {
            String especieBuscada = filtro.getText().trim();
            Sitio sitioBuscado = filtroSitio.getValue();
            List<Captura> resultados = control.consultar(pescador.getValue()).stream()
                    .filter(c -> especieBuscada.isEmpty() || c.getEspecie().equalsIgnoreCase(especieBuscada))
                    .filter(c -> sitioBuscado == null || c.getIdSitio() == sitioBuscado.getIdSitio())
                    .toList();
            var filas = control.informe(pescador.getValue(), especieBuscada, sitioBuscado);
            StringBuilder texto = new StringBuilder();
            for (var fila : filas) {
                texto.append(String.format("%s · %d capturas · media %.2f kg · máximo %.2f kg%n",
                        fila.especie(), fila.cantidad(), fila.pesoMedioKg(), fila.pesoMaximoKg()));
            }
            resumen.setAll(filas);
            lista.getItems().setAll(resultados);
            informe.setText(filas.isEmpty() ? "Sin capturas para estos filtros." : texto.toString().trim());
        };
        Button guardar = boton("Registrar captura", () -> {
            if (lugar.getValue() == null || fecha.getValue() == null || especie.getText().trim().isEmpty())
                throw new IllegalArgumentException("Indica el sitio, la fecha y la especie.");
            control.registrar(new Captura(acceso.usuario().getIdUsuario(), lugar.getValue().getIdSitio(),
                    especie.getText().trim(), fecha.getValue(), medida(talla), medida(peso), cebo.getText().trim()));
            pescador.setValue(acceso.usuario());
            filtro.clear();
            filtroSitio.setValue(null);
            consultar.ejecutar();
        });
        guardar.getStyleClass().add("principal");
        lista.setPrefHeight(240);
        lista.setPlaceholder(new Label("Sin capturas para mostrar"));
        lista.setCellFactory(v -> new ListCell<Captura>() {
            { setWrapText(true); prefWidthProperty().bind(v.widthProperty().subtract(24)); }
            @Override protected void updateItem(Captura c, boolean vacia) {
                super.updateItem(c, vacia);
                if (vacia || c == null) {
                    setText(null);
                    return;
                }
                String sitio = lugar.getItems().stream().filter(s -> s.getIdSitio() == c.getIdSitio())
                        .map(Sitio::getNombre).findFirst().orElse("Sitio " + c.getIdSitio());
                setText(c.getFecha() + " · " + c.getEspecie() + " · " + sitio + " · "
                        + c.getTallaCm() + " cm · " + c.getPesoKg() + " kg · " + c.getCebo());
            }
        });
        Button editar = boton("Editar captura", () -> {
            editarCaptura(lista.getSelectionModel().getSelectedItem());
            consultar.ejecutar();
        });
        Button borrar = boton("Borrar captura", () -> {
            Captura c = lista.getSelectionModel().getSelectedItem();
            Alert aviso = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Borrar la captura de " + c.getEspecie() + " del " + c.getFecha() + "?",
                    ButtonType.CANCEL, ButtonType.OK);
            aviso.initOwner(ventana);
            if (aviso.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                control.borrarCaptura(c);
                consultar.ejecutar();
            }
        });
        editar.setDisable(true);
        borrar.setDisable(true);
        lista.getSelectionModel().selectedItemProperty().addListener((obs, anterior, c) -> {
            // Al cambiar la selección, solo habilitamos editar y borrar si la captura pertenece al usuario de la sesión.
            boolean bloqueada = c == null || c.getIdUsuario() != acceso.usuario().getIdUsuario();
            editar.setDisable(bloqueada);
            borrar.setDisable(bloqueada);
        });
        consultar.ejecutar();
        return pagina(tarjeta("Nueva captura", campo("Sitio", lugar), campo("Fecha", fecha),
                        campo("Especie", especie), campo("Cebo", cebo), campo("Talla (cm)", talla),
                        campo("Peso (kg)", peso), guardar),
                tarjeta("Historial de capturas", campo("Pescador", pescador), campo("Especie", filtro),
                        campo("Sitio", filtroSitio), boton("Consultar", consultar),
                        boton("Limpiar filtros", () -> { filtro.clear(); filtroSitio.setValue(null); consultar.ejecutar(); }),
                        lista, editar, borrar), tarjeta("Resumen por especie", informe,
                        boton("Exportar CSV", () -> exportarInforme(resumen))));
    }

    // El CSV lleva una fila por especie con los datos del último informe que se ha consultado en pantalla.
    private void exportarInforme(List<org.example.modelo.dao.CapturaDAO.ResumenEspecie> filas) {
        if (filas.isEmpty()) throw new IllegalArgumentException("Consulta primero un informe con capturas.");
        javafx.stage.FileChooser selector = new javafx.stage.FileChooser();
        selector.setTitle("Guardar informe de capturas");
        selector.setInitialFileName("capturas-por-especie.csv");
        selector.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Archivo CSV", "*.csv"));
        java.io.File archivo = selector.showSaveDialog(ventana);
        if (archivo == null) return;
        try (var salida = java.nio.file.Files.newBufferedWriter(archivo.toPath())) {
            salida.write("\uFEFFEspecie;Capturas;Peso medio (kg);Peso máximo (kg)");
            salida.newLine();
            for (var fila : filas) {
                String especie = fila.especie();
                if (especie.stripLeading().matches("(?s)^[=+@-].*")) especie = "'" + especie;
                // En el CSV usamos punto y coma porque los pesos llevan coma decimal. Las comillas dentro del nombre se duplican.
                salida.write(String.format(java.util.Locale.forLanguageTag("es-ES"), "\"%s\";%d;%.3f;%.3f",
                        especie.replace("\"", "\"\""), fila.cantidad(), fila.pesoMedioKg(), fila.pesoMaximoKg()));
                salida.newLine();
            }
        } catch (java.io.IOException ex) {
            throw new IllegalArgumentException("No se pudo guardar el informe: " + ex.getMessage(), ex);
        }
    }
    // Abrimos el formulario con los datos actuales. Solo enviamos los cambios al controlador si se confirma el diálogo.
    private void editarCaptura(Captura c) throws SQLException {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(ventana);
        dialogo.setTitle("Editar captura");
        ComboBox<Sitio> sitio = new ComboBox<>(lugar.getItems());
        sitio.getItems().stream().filter(s -> s.getIdSitio() == c.getIdSitio())
                .findFirst().ifPresent(sitio::setValue);
        TextField especie = new TextField(c.getEspecie());
        DatePicker fecha = new DatePicker(c.getFecha());
        fecha.setEditable(false);
        TextField talla = new TextField(String.valueOf(c.getTallaCm()));
        TextField peso = new TextField(String.valueOf(c.getPesoKg()));
        TextField cebo = new TextField(c.getCebo());
        dialogo.getDialogPane().setContent(tarjeta("Datos de la captura", campo("Sitio", sitio),
                campo("Fecha", fecha), campo("Especie", especie), campo("Cebo", cebo),
                campo("Talla (cm)", talla), campo("Peso (kg)", peso)));
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        if (sitio.getValue() == null || fecha.getValue() == null || especie.getText().trim().isEmpty())
            throw new IllegalArgumentException("Indica el sitio, la fecha y la especie.");
        control.actualizarCaptura(new Captura(c.getIdCaptura(), c.getIdUsuario(), sitio.getValue().getIdSitio(),
                especie.getText().trim(), fecha.getValue(), medida(talla), medida(peso), cebo.getText().trim()));
    }
    // Admitimos tanto 2,5 como 2.5 al introducir la talla o el peso.
    private double medida(TextField campo) {
        try {
            double valor = Double.parseDouble(campo.getText().trim().replace(',', '.'));
            if (Double.isFinite(valor) && valor > 0) return valor;
        } catch (NumberFormatException ignorada) { }
        throw new IllegalArgumentException("Introduce talla y peso mayores que cero.");
    }
}
