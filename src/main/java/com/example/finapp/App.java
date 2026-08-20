package com.example.finapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        URL fxmlLocation = getClass().getResource("/com/example/finapp/fxml/dashboard-view.fxml");

        if (fxmlLocation == null) {
            // Fallback relative lookup
            fxmlLocation = getClass().getResource("fxml/dashboard-view.fxml");
        }

        if (fxmlLocation == null) {
            throw new IllegalStateException("FXML file not found!  Verify file placement under src/main/resources.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);

        Scene scene = new Scene(fxmlLoader.load(), 980, 700);

        stage.setTitle("Personal Finance & Expense Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
