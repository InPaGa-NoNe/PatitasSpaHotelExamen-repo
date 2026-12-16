package com.example.patitasspahotelexamen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

/**
 * Clase principal de lanzamiento de la aplicación JavaFX Patitas Spa & Hotel.
 */
public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Carga la vista FXML desde resources
        URL vista = getClass().getResource("/com/example/patitasspahotelexamen/view/servicio-view.fxml");
        if (vista == null) {
            throw new RuntimeException("No se encontró el archivo servicio-view.fxml");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(vista);
        Scene scene = new Scene(fxmlLoader.load(), 950, 620);
        stage.setTitle("Patitas Spa & Hotel");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}