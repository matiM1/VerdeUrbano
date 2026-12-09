package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                Main.class.getResource("/org/example/verdeurbano/gestion-solicitudes.fxml")
        );
        Scene escena = new Scene(fxmlLoader.load(), 960, 620);

        primaryStage.setTitle("VerdeUrbano — Gestión de Solicitudes");
        primaryStage.setScene(escena);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}