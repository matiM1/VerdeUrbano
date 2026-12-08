module org.example.verdeurbano {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.verdeurbano to javafx.fxml;
    exports org.example.verdeurbano;
}