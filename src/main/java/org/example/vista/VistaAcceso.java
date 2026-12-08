package org.example.vista;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.controlador.*;
import org.example.modelo.*;

class VistaAcceso extends ComponentesVista {
    private final ControladorAcceso control;

    VistaAcceso(Stage ventana, ControladorAcceso control) {
        super(ventana);
        this.control = control;
    }

    // Al pulsar Entrar se comprueban las credenciales. Si son válidas, alEntrar abre la pantalla principal.
    void abrir(Accion alEntrar) {
        TextField nombre = new TextField();
        PasswordField clave = new PasswordField();
        Button entrar = boton("Entrar", () -> {
            control.acceder(nombre.getText(), clave.getText().toCharArray(), false);
            alEntrar.ejecutar();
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
}
