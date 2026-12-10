module org.example.verdeurbano {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example to javafx.fxml;
    opens org.example.verdeurbano to javafx.fxml;
    opens org.example.controlador to javafx.fxml;

    exports org.example;
    exports org.example.verdeurbano;
    exports org.example.controlador;
    exports org.example.DAO;
    exports org.example.Modelo;
}