module org.example.et_poo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.et_poo to javafx.fxml;
    exports org.example.et_poo;
}