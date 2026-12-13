package cl.dulceencanto.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Controlador JavaFX: recibe eventos de la vista. No contiene SQL ni credenciales. */
public class MainController {
    @FXML private Label lblEstado;

    @FXML
    private void initialize() {
        lblEstado.setText("Dulce Encanto está listo para comenzar.");
    }

    @FXML
    private void mostrarMensaje() {
        lblEstado.setText("La vista y el controlador están conectados correctamente.");
    }
}
