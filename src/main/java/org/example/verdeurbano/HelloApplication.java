package org.example.verdeurbano;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("gestion-solicitudes.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 960, 620);
        stage.setTitle("VerdeUrbano  Gestión de Solicitudes");
        stage.setScene(scene);
        stage.show();
    }
}
