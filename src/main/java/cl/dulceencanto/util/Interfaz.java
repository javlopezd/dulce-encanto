package cl.dulceencanto.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.text.NumberFormat;
import java.util.Locale;

public final class Interfaz {
    public static final String HOJA_ESTILOS =
            Interfaz.class.getResource("/cl/dulceencanto/view/styles.css").toExternalForm();
    public static final String MENSAJE_DATO_INVALIDO =
            "Dato inválido. Complete los campos obligatorios y respete los rangos y opciones permitidas.";

    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private Interfaz() { }

    public static String moneda(double valor) {
        return MONEDA.format(valor);
    }

    public static void informacion(String titulo, String mensaje) {
        crear(Alert.AlertType.INFORMATION, titulo, null, mensaje).showAndWait();
    }

    public static void advertencia(String titulo, String mensaje) {
        crear(Alert.AlertType.WARNING, titulo, null, mensaje).showAndWait();
    }

    public static void error(String titulo, String cabecera, String mensaje) {
        crear(Alert.AlertType.ERROR, titulo, cabecera, mensaje).showAndWait();
    }

    public static boolean confirmar(String titulo, String cabecera, String mensaje) {
        Alert alerta = crear(Alert.AlertType.CONFIRMATION, titulo, cabecera, mensaje);
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private static Alert crear(Alert.AlertType tipo, String titulo, String cabecera, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(mensaje);
        alerta.getDialogPane().getStylesheets().add(HOJA_ESTILOS);
        return alerta;
    }
}
