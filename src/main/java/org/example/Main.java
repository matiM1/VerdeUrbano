package org.example;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;

public class Main extends Application{


        @Override
        public void start(Stage primaryStage) {
            Label mensaje = new Label("VerdeUrbano funcionando");

            Scene escena = new Scene(mensaje, 600, 400);

            primaryStage.setTitle("VerdeUrbano");
            primaryStage.setScene(escena);
            primaryStage.show();
        }

        public static void main(String[] args) {
            launch(args);
        }
    }
