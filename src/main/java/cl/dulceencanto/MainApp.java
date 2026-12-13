package cl.dulceencanto;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/cl/dulceencanto/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 760, 480);
        stage.setTitle("Dulce Encanto - Gestión de pedidos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
