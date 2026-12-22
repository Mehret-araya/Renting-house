package com.betoch;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        Label message = new Label(
            "Welcome to Betoch House Rental System!"
        );

        StackPane root = new StackPane(message);

        Scene scene = new Scene(root, 800, 500);

        stage.setTitle("Betoch - House Rental & Property Finder");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
