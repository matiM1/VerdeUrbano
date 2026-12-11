package org.example;

import javafx.application.Application;
import org.example.verdeurbano.HelloApplication;

/** Punto de arranque alternativo: delega en HelloApplication, que arma las dependencias. */
public class Main {

    public static void main(String[] args) {
        Application.launch(HelloApplication.class, args);
    }
}
