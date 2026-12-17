package cl.dulceencanto;

import cl.dulceencanto.util.Interfaz;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/cl/dulceencanto/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 960, 580);
        scene.getStylesheets().add(Interfaz.HOJA_ESTILOS);
        stage.setTitle("Dulce Encanto - Gestión de pedidos");
        stage.setMinWidth(820);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
