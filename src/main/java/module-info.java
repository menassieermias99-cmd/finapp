module com.example.finapp {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.finapp to javafx.fxml;
    opens com.example.finapp.controller to javafx.fxml;
    opens com.example.finapp.model to javafx.base;

    exports com.example.finapp;
    exports com.example.finapp.controller;
    exports com.example.finapp.model;
}