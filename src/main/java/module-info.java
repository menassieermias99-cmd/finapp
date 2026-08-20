module com.example.finapp {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.finapp to javafx.fxml;
    opens com.example.finapp.controller to javafx.fxml;

    exports com.example.finapp;

}